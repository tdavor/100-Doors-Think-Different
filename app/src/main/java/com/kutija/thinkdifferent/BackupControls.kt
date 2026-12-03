package com.kutija.thinkdifferent

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable internal fun BackupControls(save:Save){
    val ctx=LocalContext.current;val scope=rememberCoroutineScope()
    var message by remember{mutableStateOf("")}
    var pending by remember{mutableStateOf<String?>(null)}
    var busy by remember{mutableStateOf(false)}
    fun local(en:String,sv:String)=if(GameLanguage.swedish)sv else en
    val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->
        if(uri!=null){val snapshot=save.backup();busy=true;scope.launch{
            val ok=withContext(Dispatchers.IO){runCatching{ctx.contentResolver.openOutputStream(uri,"wt")!!.use{it.write(snapshot.toByteArray(Charsets.UTF_8))}}.isSuccess}
            busy=false;message=if(ok)local("Backup saved.","Säkerhetskopian sparades.") else local("Could not save backup.","Kunde inte spara säkerhetskopian.")
        }}
    }
    val restore=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
        if(uri!=null){busy=true;scope.launch{
            val data=withContext(Dispatchers.IO){runCatching{ctx.contentResolver.openInputStream(uri)!!.use{input->
                val out=java.io.ByteArrayOutputStream();val buffer=ByteArray(4096)
                while(true){val n=input.read(buffer);if(n<0)break;require(out.size()+n<=2_000_000);out.write(buffer,0,n)}
                out.toString("UTF-8")
            }}.getOrNull()}
            busy=false
            if(data!=null)pending=data else message=local("Could not read backup.","Kunde inte läsa säkerhetskopian.")
        }}
    }
    LText(local("Backup & restore","Säkerhetskopiera och återställ"),modifier=Modifier.padding(top=10.dp))
    LText(local("Save progress, coins, hints and bonus claims in a local JSON file. No account needed.","Spara framsteg, mynt, ledtrådar och bonusar i en lokal JSON-fil. Inget konto krävs."))
    OutlinedButton(onClick={export.launch("100-Doors-backup.json")},enabled=!busy,modifier=Modifier.fillMaxWidth()){LText(local("Export progress","Exportera framsteg"))}
    OutlinedButton(onClick={restore.launch(arrayOf("application/json","text/plain","application/octet-stream"))},enabled=!busy,modifier=Modifier.fillMaxWidth()){LText(local("Restore progress","Återställ framsteg"))}
    pending?.let{data->AlertDialog(onDismissRequest={pending=null},title={LText(local("Restore backup?","Återställ säkerhetskopia?"))},text={LText(local("This replaces the current local progress and rewards with the backup.","Detta ersätter aktuella lokala framsteg och belöningar med säkerhetskopian."))},confirmButton={TextButton(onClick={val ok=save.restore(data);pending=null;message=if(ok)local("Progress restored.","Framstegen återställdes.") else local("Invalid backup. Nothing changed.","Ogiltig säkerhetskopia. Inget ändrades.")}){LText(local("Restore","Återställ"))}},dismissButton={TextButton(onClick={pending=null}){LText("Cancel")}})}
    if(message.isNotEmpty())LText(message)
}
