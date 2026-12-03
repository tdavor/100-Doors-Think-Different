package com.kutija.thinkdifferent

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val REPO="tdavor/100-Doors-Think-Different"
private const val API="https://api.github.com/repos/$REPO"
private const val LIMIT=100L*1024*1024
private const val KEY_ALIAS="doors_update_token_v1"
private class TokenStore(private val ctx:Context){
    private val pref=ctx.getSharedPreferences("doors_updater_private",Context.MODE_PRIVATE)
    private fun key():SecretKey {
        val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
        (ks.getKey(KEY_ALIAS,null) as? SecretKey)?.let{return it}
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore").apply{
            init(KeyGenParameterSpec.Builder(KEY_ALIAS,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        }.generateKey()
    }
    fun get():String=runCatching{
        val value=pref.getString("token",null)?:return ""
        val parts=value.split(":");require(parts.size==2)
        val c=Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,Base64.decode(parts[0],Base64.NO_WRAP)))
        c.doFinal(Base64.decode(parts[1],Base64.NO_WRAP)).toString(Charsets.UTF_8)
    }.getOrDefault("")
    fun set(token:String){
        if(token.isBlank()){pref.edit().remove("token").apply();return}
        val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key())
        val encoded=Base64.encodeToString(c.iv,Base64.NO_WRAP)+":"+Base64.encodeToString(c.doFinal(token.trim().toByteArray()),Base64.NO_WRAP)
        pref.edit().putString("token",encoded).apply()
    }
}

private class AccessNeeded:Exception()
private data class Offer(val code:Long,val name:String,val asset:Long,val hash:String,val size:Long)
private fun hex(bytes:ByteArray)=bytes.joinToString(""){"%02x".format(it.toInt() and 255)}
private fun trustedHost(host:String)=host=="api.github.com"||host=="github.com"||host.endsWith(".githubusercontent.com")||host=="githubusercontent.com"
private inline fun <T> request(path:String,token:String,accept:String,read:(InputStream)->T):T {
    var url=URL(path)
    repeat(5){
        require(url.protocol=="https"&&trustedHost(url.host)&&url.userInfo==null){"Untrusted update host"}
        val c=url.openConnection() as HttpURLConnection
        try{
            c.instanceFollowRedirects=false;c.connectTimeout=10000;c.readTimeout=20000
            c.setRequestProperty("Accept",accept);c.setRequestProperty("User-Agent","ThinkDifferent-Android")
            if(url.host=="api.github.com"&&token.isNotBlank())c.setRequestProperty("Authorization","Bearer $token")
            val status=c.responseCode
            if(status in listOf(301,302,303,307,308)){
                val next=c.getHeaderField("Location")?:error("Missing redirect")
                url=URL(url,next)
            }else{
                if(status==401||status==403||status==404)throw AccessNeeded()
                require(status==200){"Update server returned HTTP $status"}
                return c.inputStream.use(read)
            }
        }finally{c.disconnect()}
    }
    error("Too many redirects")
}
private fun smallText(input:InputStream,max:Int=1024*1024):String {
    val out=java.io.ByteArrayOutputStream();val b=ByteArray(8192)
    while(true){val n=input.read(b);if(n<0)break;require(out.size()+n<=max){"Update metadata too large"};out.write(b,0,n)}
    return out.toString("UTF-8")
}
private fun jsonAsset(id:Long,token:String)=JSONObject(request("$API/releases/assets/$id",token,"application/octet-stream"){smallText(it,65536)})
private fun code(info:PackageInfo)=if(Build.VERSION.SDK_INT>=28)info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()
@Suppress("DEPRECATION")
private fun signatures(info:PackageInfo):Set<String>{
    val sig=if(Build.VERSION.SDK_INT>=28)info.signingInfo?.apkContentsSigners else info.signatures
    return sig.orEmpty().map{hex(MessageDigest.getInstance("SHA-256").digest(it.toByteArray()))}.toSet()
}
@Suppress("DEPRECATION")
private fun verifyApk(ctx:Context,file:File,offer:Offer){
    val flags=if(Build.VERSION.SDK_INT>=28)PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
    val current=ctx.packageManager.getPackageInfo(ctx.packageName,flags)
    val next=ctx.packageManager.getPackageArchiveInfo(file.absolutePath,flags)?:error("Invalid APK")
    require(next.packageName==ctx.packageName&&code(next)==offer.code&&code(next)>code(current)){"Unexpected package or version"}
    val currentSigners=signatures(current)
    require(currentSigners.isNotEmpty()&&currentSigners==signatures(next)){"Signing key differs. Android cannot install this update over the current version."}
}
class GameUpdater internal constructor(private val ctx:Context,private val scope:CoroutineScope){
    private val store=TokenStore(ctx)
    var busy by mutableStateOf(false);private set
    var progress by mutableFloatStateOf(0f);private set
    var status by mutableStateOf("Checking for updates at startup…");private set
    var tokenDialog by mutableStateOf(false)
    var hasToken by mutableStateOf(store.get().isNotBlank());private set
    var message by mutableStateOf<String?>(null)
    private var offer by mutableStateOf<Offer?>(null)
    var showOffer by mutableStateOf(false)
    private var pending by mutableStateOf<File?>(null)
    val availableName get()=offer?.name
    val ready get()=pending?.exists()==true
    private val currentCode=code(ctx.packageManager.getPackageInfo(ctx.packageName,0))
    fun saveToken(value:String){
        try{store.set(value);hasToken=value.isNotBlank();tokenDialog=false;check(true)}
        catch(e:Exception){message="Could not securely save the GitHub credential."}
    }
    fun check(manual:Boolean){
        if(busy)return
        busy=true;status="Checking for updates…"
        scope.launch{
            try{
                val result=withContext(Dispatchers.IO){
                    val token=store.get()
                    val releases=JSONArray(request("$API/releases?per_page=30",token,"application/vnd.github+json"){smallText(it,4*1024*1024)})
                    val candidates=mutableListOf<Triple<Long,Long,Long>>()
                    val pattern=Regex("^Android test build v[0-9.]+ \\(([0-9]+)\\)$")
                    for(i in 0 until releases.length()){
                        val r=releases.getJSONObject(i);if(r.optBoolean("draft"))continue
                        val version=pattern.matchEntire(r.optString("name"))?.groupValues?.get(1)?.toLongOrNull()?:continue
                        if(version<=currentCode)continue
                        val assets=r.optJSONArray("assets")?:continue
                        var apk=0L;var meta=0L
                        for(j in 0 until assets.length()){val a=assets.getJSONObject(j);if(a.optString("state")!="uploaded")continue
                            when(a.optString("name")){"ThinkDifferent-debug.apk"->apk=a.getLong("id");"update.json"->meta=a.getLong("id")}
                        }
                        if(apk>0&&meta>0)candidates.add(Triple(version,apk,meta))
                    }
                    val candidate=candidates.maxByOrNull{it.first}
                    if(candidate==null)null else{
                        val (version,apk,meta)=candidate
                        val j=jsonAsset(meta,token);val hash=j.getString("sha256");val size=j.getLong("size")
                        require(j.getBoolean("stableSigning")&&j.getLong("versionCode")==version&&j.getString("packageName")==ctx.packageName&&hash.matches(Regex("[0-9a-f]{64}"))&&size in 1L..LIMIT){"Invalid release metadata"}
                        Offer(version,j.getString("versionName"),apk,hash,size)
                    }
                }
                offer=result;pending=null
                if(result!=null){status="Version ${result.name} is available";showOffer=true}
                else{status="No newer compatible test release found";if(manual)message=status}
            }catch(e:CancellationException){throw e}
            catch(e:AccessNeeded){status="Private GitHub repository: access required";if(manual)tokenDialog=true}
            catch(e:Exception){status="Update check unavailable";if(manual)message="Unable to check for updates. Check your connection and try again."}
            finally{busy=false}
        }
    }
    fun download(){
        val update=offer?:return;if(busy)return
        busy=true;progress=0f;status="Downloading ${update.name}…";showOffer=false
        scope.launch{
            val folder=File(ctx.cacheDir,"updates").apply{mkdirs()}
            val temp=File(folder,"update-part.apk");val apk=File(folder,"update.apk")
            try{
                withContext(Dispatchers.IO){
                    val digest=MessageDigest.getInstance("SHA-256");var total=0L
                    request("$API/releases/assets/${update.asset}",store.get(),"application/octet-stream"){input->
                        temp.outputStream().use{output->
                            val buf=ByteArray(65536)
                            while(true){coroutineContext.ensureActive();val n=input.read(buf);if(n<0)break
                                total+=n;require(total<=update.size&&total<=LIMIT){"Unexpected download size"}
                                digest.update(buf,0,n);output.write(buf,0,n)
                                if(total%(1024*1024)<buf.size)withContext(Dispatchers.Main){progress=total.toFloat()/update.size}
                            }
                        }
                    }
                    require(total==update.size&&hex(digest.digest())==update.hash){"APK integrity check failed"}
                    verifyApk(ctx,temp,update)
                    if(apk.exists())apk.delete()
                    require(temp.renameTo(apk)){"Unable to save verified update"}
                }
                pending=apk;progress=1f;status="Update verified and ready";showOffer=true
            }catch(e:CancellationException){throw e}
            catch(e:Exception){status="Update could not be installed";message=e.message?.takeIf{it.contains("Signing key")||it.contains("integrity")}?: "Download or verification failed. Please try again."}
            finally{temp.delete();busy=false}
        }
    }
    fun install(){
        val apk=pending?:return
        if(!apk.exists()){message="Download expired. Please check again.";return}
        try{
            if(!ctx.packageManager.canRequestPackageInstalls()){
                ctx.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:${ctx.packageName}")))
                message="Allow installation from this app in Android settings, then return and tap Install update again."
                return
            }
            val uri=FileProvider.getUriForFile(ctx,"${ctx.packageName}.updates",apk)
            ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
            showOffer=false
        }catch(e:Exception){message="Android could not open the package installer."}
    }
}
@Composable fun rememberGameUpdater():GameUpdater{
    val ctx=LocalContext.current;val scope=rememberCoroutineScope()
    val updater=remember(ctx){GameUpdater(ctx,scope)}
    LaunchedEffect(updater){updater.check(false)}
    return updater
}
@Composable fun GameUpdateSettings(updater:GameUpdater){
    OutlinedButton(onClick={updater.check(true)},enabled=!updater.busy,modifier=Modifier.fillMaxWidth()){LText("Check for updates")}
    LText(updater.status,fontSize=12.sp)
    if(updater.availableName!=null)TextButton(onClick={updater.showOffer=true},enabled=!updater.busy){LText("View available update")}
    if(updater.ready)Button(onClick={updater.install()},modifier=Modifier.fillMaxWidth()){LText("Install update")}
    TextButton(onClick={updater.tokenDialog=true},enabled=!updater.busy){LText(if(updater.hasToken)"Manage private GitHub access" else "Set up private GitHub access")}
    LText("Checks automatically when the game starts. Test updates are downloaded inside the game and installed with Android confirmation.",fontSize=12.sp)
}
@Composable fun GameUpdateDialogs(updater:GameUpdater){
    if(updater.showOffer&&updater.availableName!=null&&updater.message==null)AlertDialog(
        onDismissRequest={updater.showOffer=false},
        title={LText("Update available")},
        text={LText(if(updater.ready)"Version ${updater.availableName} is downloaded and verified. Install it to keep your progress." else "Version ${updater.availableName} is available. Download and install it without leaving the game.")},
        confirmButton={TextButton(onClick={if(updater.ready)updater.install()else updater.download()},enabled=!updater.busy){LText(if(updater.ready)"Install update" else "Download update")}},
        dismissButton={TextButton(onClick={updater.showOffer=false}){LText("Later")}})
    if(updater.busy&&updater.status.startsWith("Downloading"))AlertDialog(onDismissRequest={},title={LText("Downloading update")},text={Column{LinearProgressIndicator(progress={updater.progress},modifier=Modifier.fillMaxWidth());LText("${(updater.progress*100).toInt()}%")}},confirmButton={})
    updater.message?.let{msg->AlertDialog(onDismissRequest={updater.message=null},title={LText("Updates")},text={LText(msg)},confirmButton={TextButton(onClick={updater.message=null}){LText("OK")}})}
    if(updater.tokenDialog){
        var input by remember{mutableStateOf("")}
        AlertDialog(onDismissRequest={updater.tokenDialog=false},title={LText("Private repository access")},
            text={Column{LText("Create a fine-grained GitHub token restricted to this repository with Contents: Read-only. It is encrypted on this device. No token is required if releases are public.");Spacer(Modifier.height(8.dp));OutlinedTextField(value=input,onValueChange={input=it},label={LText("GitHub read-only token")},visualTransformation=PasswordVisualTransformation(),singleLine=true)}},
            confirmButton={TextButton(onClick={updater.saveToken(input)},enabled=input.isNotBlank()){LText("Save and check")}},
            dismissButton={Row{if(updater.hasToken)TextButton(onClick={updater.saveToken("")}){LText("Remove access")};TextButton(onClick={updater.tokenDialog=false}){LText("Cancel")}}})
    }
}
