package com.kutija.thinkdifferent

/** Story unlocks are derived from normal completion, so upgrades, old backups
 * and progress resets need no migration or separate unlock flags. */
object ArchitectStory {
    data class Letter(val door:Int,val title:String,val titleSv:String,val body:String,val bodySv:String,val word:String,val wordSv:String){
        fun title(swedish:Boolean)=if(swedish)titleSv else title
        fun body(swedish:Boolean)=if(swedish)bodySv else body
        fun word(swedish:Boolean)=if(swedish)wordSv else word
    }
    val letters=listOf(
        Letter(10,"The first note","Den första lappen",
            "To the curious traveller: I built these doors for a reason. The forest remembers every visitor, yet only a few notice what is hidden in plain sight. Keep this scrap. There are nine more.",
            "Till den nyfikna resenären: Jag byggde dessa dörrar av en anledning. Skogen minns varje besökare, men bara ett fåtal ser det som ligger öppet framför dem. Spara denna lapp. Det finns nio till.","The","Den"),
        Letter(20,"Under the roots","Under rötterna",
            "You have crossed the forest. Once, I believed that strength could open any lock. The roots taught me otherwise. Even the greatest tree begins with a tiny seed. Carry that lesson to the temple.",
            "Du har passerat skogen. En gång trodde jag att styrka kunde öppna vilket lås som helst. Rötterna lärde mig något annat. Även det största trädet börjar med ett litet frö. Ta med dig den lärdomen till templet.","real","verkliga"),
        Letter(30,"A missing inscription","En saknad inskription",
            "The temple's keepers guarded a treasure that no one could touch. They looked for an object, but forgot to ask what the treasure meant. I left a word on each letter, in the order you find them.",
            "Templets väktare vaktade en skatt som ingen kunde röra. De letade efter ett föremål men glömde att fråga vad skatten betydde. Jag lämnade ett ord på varje brev, i den ordning du hittar dem.","key","nyckeln"),
        Letter(40,"The stone mechanism","Stenmekanismen",
            "I worked for years to make a perfect machine. One morning a visitor solved it without following my instructions. That was the day I understood that a good question is worth more than a perfect rule.",
            "I många år arbetade jag på en perfekt maskin. En morgon löste en besökare den utan att följa mina instruktioner. Då förstod jag att en bra fråga är värd mer än en perfekt regel.","was","var"),
        Letter(50,"An unfinished experiment","Ett ofullbordat experiment",
            "In the laboratory, the instruments told me everything except the one thing I wanted to know. Why do we stop looking when the obvious answer fails? I kept the experiment unfinished so someone else could continue it.",
            "I laboratoriet berättade instrumenten allt utom det enda jag ville veta. Varför slutar vi leta när det uppenbara svaret inte fungerar? Jag lämnade experimentet ofullbordat så att någon annan kunde fortsätta.","never","aldrig"),
        Letter(60,"The quiet machine","Den tysta maskinen",
            "Listen carefully to the machines, even when they are silent. They reveal how small changes can affect an entire system. The laboratory is behind you now; the castle holds a different kind of mystery.",
            "Lyssna noga på maskinerna, även när de är tysta. De visar hur små förändringar kan påverka ett helt system. Laboratoriet ligger nu bakom dig. Slottet gömmer en annan sorts gåta.","hidden","gömd"),
        Letter(70,"The king's mirror","Kungens spegel",
            "The king commissioned a mirror that would show him all the answers. It showed only his own face. He called it broken. I thought it was the most honest invention in the castle.",
            "Kungen beställde en spegel som skulle visa honom alla svar. Den visade bara hans eget ansikte. Han kallade den trasig. Jag tyckte att den var slottets ärligaste uppfinning.","you","du"),
        Letter(80,"The empty throne","Den tomma tronen",
            "The throne room was empty when I returned. I finally stopped building locks to keep people out and began building them to invite people in. Beyond the portal, the last twenty doors await.",
            "Tronsalen var tom när jag återvände. Till slut slutade jag bygga lås för att hålla människor ute och började bygga dem för att bjuda in dem. Bortom portalen väntar de sista tjugo dörrarna.","learned","lärde"),
        Letter(90,"The last corridor","Den sista korridoren",
            "There is no map beyond this point. You have already learned the skills you need: patience, attention, and the courage to try again. My final letter waits behind the hundredth door.",
            "Härifrån finns ingen karta. Du har redan lärt dig det du behöver: tålamod, uppmärksamhet och modet att försöka igen. Mitt sista brev väntar bakom den hundrade dörren.","to","dig"),
        Letter(100,"The architect's farewell","Arkitektens farväl",
            "You found every fragment. Read the ten marked words together. The doors were never the destination. They were a way to discover something that was with you from the beginning. Thank you for completing my unfinished work.",
            "Du hittade varje fragment. Läs de tio markerade orden tillsammans. Dörrarna var aldrig målet. De var ett sätt att upptäcka något som fanns hos dig från början. Tack för att du slutförde mitt ofullbordade arbete.","see","se")
    )
    fun unlocked(done:Set<Int>)=letters.filter{letter->(1..letter.door).all{it in done}}
    fun newlyUnlocked(before:Set<Int>,after:Set<Int>)=unlocked(after).filter{it.door !in unlocked(before).map{l->l.door}.toSet()}
    fun complete(done:Set<Int>)=unlocked(done).size==letters.size
    fun finalMessage(done:Set<Int>,swedish:Boolean):String?{
        if(!complete(done))return null
        return letters.mapIndexed{i,l->l.word(swedish)+when(i){5->";";9->".";else->""}}.joinToString(" ")
    }
}
