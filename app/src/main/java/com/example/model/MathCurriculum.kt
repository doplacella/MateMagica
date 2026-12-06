package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyOrange

enum class MathTopicId(val id: String) {
    ADDITION("addition"),
    MULTIPLICATION("multiplication"),
    DIVISION("division"),
    FRACTIONS("fractions"),
    GEOMETRY("geometry");

    companion object {
        fun fromId(raw: String): MathTopicId =
            entries.firstOrNull { it.id == raw } ?: ADDITION
    }
}

enum class ActivityType {
    LESSON,
    GAME,
    TEST;

    companion object {
        fun fromRaw(raw: String): ActivityType =
            entries.firstOrNull { it.name == raw } ?: TEST
    }
}

data class MathTopic(
    val topicId: MathTopicId,
    val title: String,
    val subtitle: String,
    val gradeRange: String,
    val accentColor: Color,
    val simpleExplanation: List<String>,
    val gufettoTip: String,
    val realLifeExample: String
)

data class QuizQuestion(
    val id: String,
    val topicId: MathTopicId,
    val prompt: String,
    val visualHint: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val difficultyGrade: Int
)

data class RewardBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val accentColor: Color
)

data class StickerItem(
    val id: String,
    val name: String,
    val emoji: String,
    val costStars: Int,
    val description: String
)

object MathCurriculum {
    val topics: List<MathTopic> = listOf(
        MathTopic(
            topicId = MathTopicId.ADDITION,
            title = "Addizioni e Sottrazioni",
            subtitle = "Salta sulla linea dei numeri e unisci i blocchi",
            gradeRange = "1ª - 3ª Elementare",
            accentColor = MagicIndigo,
            simpleExplanation = listOf(
                "Addizionare (+) vuol dire mettere insieme più quantità o fare salti in avanti sulla linea dei numeri.",
                "Sottrarre (-) vuol dire togliere una parte o fare salti all'indietro per scoprire quanto resta.",
                "Trucco magico: se cambi l'ordine nell'addizione (3 + 5 oppure 5 + 3), il risultato è sempre lo stesso!"
            ),
            gufettoTip = "Prova a partire dal numero più grande e conta i salti in avanti con la rana!",
            realLifeExample = "Se hai 7 figurine e un amico te ne regala 5, fai 7 + 5 = 12 figurine!"
        ),
        MathTopic(
            topicId = MathTopicId.MULTIPLICATION,
            title = "Moltiplicazioni e Tabelline",
            subtitle = "Costruisci rettangoli di stelle per capire le tabelline",
            gradeRange = "2ª - 4ª Elementare",
            accentColor = SunnyOrange,
            simpleExplanation = listOf(
                "La moltiplicazione (×) è un'addizione ripetuta super veloce: 3 × 4 significa sommare 4 per 3 volte (4 + 4 + 4).",
                "Immagina i numeri come righe e colonne di stelline: formano sempre un rettangolo ordinato!",
                "Qualsiasi numero moltiplicato per 0 dà sempre 0, e per 1 resta uguale a se stesso."
            ),
            gufettoTip = "Se dimentichi 6 × 4, pensa a 5 × 4 = 20 e aggiungi un altro 4: fa 24!",
            realLifeExample = "In una scatola ci sono 4 file da 6 cioccolatini: 4 × 6 = 24 cioccolatini!"
        ),
        MathTopic(
            topicId = MathTopicId.DIVISION,
            title = "Divisioni in Parti Uguali",
            subtitle = "Distribuisci i biscotti ai mostriciattoli senza litigare",
            gradeRange = "3ª - 5ª Elementare",
            accentColor = EmeraldSuccess,
            simpleExplanation = listOf(
                "Dividere (÷) vuol dire spartire una quantità in gruppi tutti uguali, così nessuno riceve di meno.",
                "La divisione è l'operazione opposta della moltiplicazione: se 4 × 5 = 20, allora 20 ÷ 4 = 5!",
                "A volte avanza qualcosa che non si può dividere intero: quel pezzetto si chiama Resto."
            ),
            gufettoTip = "Per fare 18 ÷ 3, chiediti: quale numero nella tabellina del 3 fa 18? È il 6!",
            realLifeExample = "12 fragole divise in parti uguali tra 4 amici fanno 3 fragole ciascuno!"
        ),
        MathTopic(
            topicId = MathTopicId.FRACTIONS,
            title = "Il Mondo delle Frazioni",
            subtitle = "Taglia la pizza magica in fette uguali e confrontale",
            gradeRange = "3ª - 5ª Elementare",
            accentColor = MagicCoral,
            simpleExplanation = listOf(
                "Una frazione rappresenta una o più parti di un intero diviso in fette tutte uguali.",
                "Il numero sotto (Denominatore) dice in quante fette è stata divisa tutta la pizza.",
                "Il numero sopra (Numeratore) dice quante fette stai prendendo tu!"
            ),
            gufettoTip = "Quando numeratore e denominatore sono uguali (come 4/4), hai preso tutta la pizza intera!",
            realLifeExample = "Se dividi una tavoletta di cioccolato in 4 quadretti e ne mangi 3, hai mangiato 3/4!"
        ),
        MathTopic(
            topicId = MathTopicId.GEOMETRY,
            title = "Geometria: Forme e Aree",
            subtitle = "Esplora perimetro e area sulla lavagna a puntini",
            gradeRange = "1ª - 5ª Elementare",
            accentColor = GrapePurple,
            simpleExplanation = listOf(
                "Il Perimetro è la lunghezza di tutto il contorno di una figura, come una recinzione intorno a un giardino.",
                "L'Area misura quanto spazio c'è dentro la figura, contando i quadretti unitari.",
                "Nel quadrato tutti i 4 lati sono uguali; nel rettangolo i lati opposti sono uguali a due a due."
            ),
            gufettoTip = "Per il perimetro fai il giro di tutti i lati sommandoli; per l'area di un rettangolo moltiplica base × altezza!",
            realLifeExample = "Un orto lungo 4 metri e largo 3 metri ha un'area di 4 × 3 = 12 metri quadrati!"
        )
    )

    val badges: List<RewardBadge> = listOf(
        RewardBadge("first_step", "Primo Passo", "Completa la tua prima attività di matematica", "star", SunnyOrange),
        RewardBadge("quiz_ace", "Genio del Test", "Ottieni almeno 80% in un test di verifica", "trophy", MagicIndigo),
        RewardBadge("table_master", "Re delle Tabelline", "Supera un'attività sulle moltiplicazioni", "bolt", SkyBlue),
        RewardBadge("pizza_chef", "Chef delle Frazioni", "Esplora o completa un test sulle frazioni", "pie", MagicCoral),
        RewardBadge("geo_architect", "Architetto Magico", "Completa una sfida di geometria", "shapes", GrapePurple),
        RewardBadge("streak_3", "Costanza Stellare", "Raggiungi 3 attività completate!", "flame", EmeraldSuccess)
    )

    val stickers: List<StickerItem> = listOf(
        StickerItem("wand", "Bacchetta Stellare", "🪄", 15, "Una bacchetta che trasforma i calcoli in giochi"),
        StickerItem("rocket", "Razzo Numerico", "🚀", 25, "Vola velocissimo tra le tabelline"),
        StickerItem("pizza_crown", "Corona Pizza", "🍕", 30, "Per i veri esperti delle frazioni"),
        StickerItem("owl_cape", "Mantello di Gufetto", "🦉", 40, "Il mantello magico del maestro Gufetto"),
        StickerItem("diamond", "Gemma del Sapere", "💎", 60, "Brilla come un vero campione di MateMagica")
    )

    val questionBank: List<QuizQuestion> = listOf(
        // ADDITION & SUBTRACTION
        QuizQuestion(
            id = "add_1", topicId = MathTopicId.ADDITION,
            prompt = "Quanto fa 8 + 6?",
            visualHint = "Parti da 8 sulla linea dei numeri e fai 6 salti in avanti.",
            options = listOf("12", "14", "15", "13"), correctIndex = 1,
            explanation = "8 + 2 fa 10, poi aggiungi ancora 4 e arrivi a 14!", difficultyGrade = 1
        ),
        QuizQuestion(
            id = "add_2", topicId = MathTopicId.ADDITION,
            prompt = "Leo ha 15 mele e ne regala 7. Quante gliene restano?",
            visualHint = "Fai 15 - 7 tornando indietro di 7 passi.",
            options = listOf("8", "9", "7", "6"), correctIndex = 0,
            explanation = "15 - 5 = 10, poi togli ancora 2 e resta 8!", difficultyGrade = 1
        ),
        QuizQuestion(
            id = "add_3", topicId = MathTopicId.ADDITION,
            prompt = "Quanto fa 27 + 15?",
            visualHint = "Somma prima le decine (20 + 10) e poi le unità (7 + 5).",
            options = listOf("32", "41", "42", "43"), correctIndex = 2,
            explanation = "20 + 10 = 30 e 7 + 5 = 12. Insieme fanno 30 + 12 = 42!", difficultyGrade = 2
        ),
        QuizQuestion(
            id = "add_4", topicId = MathTopicId.ADDITION,
            prompt = "Completa: 19 + ___ = 30",
            visualHint = "Quanti passi mancano da 19 per arrivare a 30?",
            options = listOf("9", "10", "11", "12"), correctIndex = 2,
            explanation = "Da 19 a 20 manca 1, e da 20 a 30 mancano 10. Quindi 1 + 10 = 11!", difficultyGrade = 2
        ),
        QuizQuestion(
            id = "add_5", topicId = MathTopicId.ADDITION,
            prompt = "Quanto fa 100 - 36?",
            visualHint = "Togli prima 30 da 100 (= 70), poi togli 6.",
            options = listOf("64", "74", "66", "54"), correctIndex = 0,
            explanation = "100 - 30 = 70, e 70 - 6 = 64!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "add_6", topicId = MathTopicId.ADDITION,
            prompt = "In classe ci sono 14 bambine e 13 bambini. Quanti alunni in tutto?",
            visualHint = "Unisci 14 + 13.",
            options = listOf("26", "27", "28", "25"), correctIndex = 1,
            explanation = "14 + 13 = 27 alunni!", difficultyGrade = 2
        ),

        // MULTIPLICATION
        QuizQuestion(
            id = "mul_1", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Quanto fa 4 × 3?",
            visualHint = "Immagina 4 righe con 3 stelline in ogni riga (3 + 3 + 3 + 3).",
            options = listOf("7", "10", "12", "16"), correctIndex = 2,
            explanation = "4 volte 3 fa 3 + 3 + 3 + 3 = 12!", difficultyGrade = 2
        ),
        QuizQuestion(
            id = "mul_2", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Quanto fa 6 × 5?",
            visualHint = "Conta per 5 per 6 volte: 5, 10, 15, 20...",
            options = listOf("25", "30", "35", "20"), correctIndex = 1,
            explanation = "6 × 5 = 30! Tutti i numeri per 5 finiscono con 0 o 5.", difficultyGrade = 2
        ),
        QuizQuestion(
            id = "mul_3", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Un ragno ha 8 zampe. Quante zampe hanno 3 ragni insieme?",
            visualHint = "Calcola 8 × 3.",
            options = listOf("16", "21", "24", "28"), correctIndex = 2,
            explanation = "3 ragni × 8 zampe = 24 zampe!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "mul_4", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Quanto fa 7 × 8?",
            visualHint = "Ricorda: 5, 6, 7, 8 -> 56 = 7 × 8!",
            options = listOf("54", "56", "48", "63"), correctIndex = 1,
            explanation = "7 × 8 = 56! È una rima facile da ricordare: 5-6-7-8!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "mul_5", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Quanto fa 9 × 4?",
            visualHint = "Fai 10 × 4 = 40 e poi togli 4.",
            options = listOf("32", "34", "36", "38"), correctIndex = 2,
            explanation = "9 × 4 è come 40 - 4 = 36!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "mul_6", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Quale moltiplicazione dà risultato 0?",
            visualHint = "Lo zero trasforma qualsiasi moltiplicazione in zero!",
            options = listOf("9 × 1", "0 × 12", "1 × 1", "5 × 2"), correctIndex = 1,
            explanation = "Qualsiasi numero moltiplicato per 0 fa sempre 0!", difficultyGrade = 2
        ),

        // DIVISION
        QuizQuestion(
            id = "div_1", topicId = MathTopicId.DIVISION,
            prompt = "Dividi 12 biscotti tra 3 amici in parti uguali. Quanti a testa?",
            visualHint = "Quale numero per 3 fa 12?",
            options = listOf("3", "4", "5", "6"), correctIndex = 1,
            explanation = "12 ÷ 3 = 4 perché 3 × 4 = 12!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "div_2", topicId = MathTopicId.DIVISION,
            prompt = "Quanto fa 20 ÷ 4?",
            visualHint = "Dividi 20 in 4 gruppi uguali.",
            options = listOf("4", "5", "6", "10"), correctIndex = 1,
            explanation = "20 ÷ 4 = 5 perché 4 × 5 = 20!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "div_3", topicId = MathTopicId.DIVISION,
            prompt = "Quanto fa 36 ÷ 6?",
            visualHint = "Pensa alla tabellina del 6.",
            options = listOf("5", "6", "7", "8"), correctIndex = 1,
            explanation = "6 × 6 = 36, quindi 36 ÷ 6 = 6!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "div_4", topicId = MathTopicId.DIVISION,
            prompt = "Hai 14 caramelle e le dividi tra 4 bambini. Qual è il resto?",
            visualHint = "4 × 3 = 12... quante caramelle avanzano da 14?",
            options = listOf("0", "1", "2", "3"), correctIndex = 2,
            explanation = "Ogni bambino prende 3 caramelle (12 in tutto) e ne avanzano 2 di resto!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "div_5", topicId = MathTopicId.DIVISION,
            prompt = "Quanto fa 45 ÷ 5?",
            visualHint = "Conta per 5 fino a 45.",
            options = listOf("7", "8", "9", "10"), correctIndex = 2,
            explanation = "45 ÷ 5 = 9 perché 5 × 9 = 45!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "div_6", topicId = MathTopicId.DIVISION,
            prompt = "Qual è la metà di 48?",
            visualHint = "Fare la metà significa dividere per 2.",
            options = listOf("22", "24", "26", "14"), correctIndex = 1,
            explanation = "48 ÷ 2 = 24! La metà di 40 è 20 e la metà di 8 è 4.", difficultyGrade = 4
        ),

        // FRACTIONS
        QuizQuestion(
            id = "frac_1", topicId = MathTopicId.FRACTIONS,
            prompt = "Una pizza ha 4 fette uguali e ne mangi 1. Che frazione hai mangiato?",
            visualHint = "1 fetta presa sopra, 4 fette totali sotto.",
            options = listOf("1/2", "1/4", "4/1", "3/4"), correctIndex = 1,
            explanation = "1 fetta su 4 si scrive 1/4 (un quarto)!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "frac_2", topicId = MathTopicId.FRACTIONS,
            prompt = "Quale frazione rappresenta la metà esatta di una torta?",
            visualHint = "Dividi in 2 parti uguali e prendine 1.",
            options = listOf("1/3", "2/3", "1/2", "1/4"), correctIndex = 2,
            explanation = "1/2 significa una parte su due, cioè esattamente la metà!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "frac_3", topicId = MathTopicId.FRACTIONS,
            prompt = "In 3/5, come si chiama il numero 5 sotto la linea?",
            visualHint = "È il numero che dà il nome alle fette totali.",
            options = listOf("Numeratore", "Denominatore", "Quoziente", "Addendo"), correctIndex = 1,
            explanation = "Il numero sotto è il Denominatore e indica in quante parti è diviso l'intero!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "frac_4", topicId = MathTopicId.FRACTIONS,
            prompt = "Quale frazione equivale a un intero (tutta la pizza)?",
            visualHint = "Numeratore e denominatore devono essere uguali.",
            options = listOf("3/4", "5/5", "1/5", "2/4"), correctIndex = 1,
            explanation = "5/5 significa prendere tutte e 5 le fette su 5, quindi 1 intero!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "frac_5", topicId = MathTopicId.FRACTIONS,
            prompt = "Tra 1/2 e 1/4, quale frazione è più grande?",
            visualHint = "Meglio dividere una pizza in 2 fette grandi o in 4 più piccole?",
            options = listOf("1/2", "1/4", "Sono uguali", "Non si può sapere"), correctIndex = 0,
            explanation = "Meno fette fai, più ogni fetta è grande: 1/2 è il doppio di 1/4!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "frac_6", topicId = MathTopicId.FRACTIONS,
            prompt = "Quanto fa 2/6 + 3/6?",
            visualHint = "Il denominatore 6 resta uguale, somma i numeratori!",
            options = listOf("5/12", "5/6", "6/6", "1/6"), correctIndex = 1,
            explanation = "2 fette su 6 più 3 fette su 6 fanno 5/6!", difficultyGrade = 5
        ),

        // GEOMETRY
        QuizQuestion(
            id = "geo_1", topicId = MathTopicId.GEOMETRY,
            prompt = "Un quadrato ha il lato lungo 5 cm. Quanto misura il suo perimetro?",
            visualHint = "Il quadrato ha 4 lati tutti uguali: somma 5 + 5 + 5 + 5.",
            options = listOf("10 cm", "15 cm", "20 cm", "25 cm"), correctIndex = 2,
            explanation = "Perimetro del quadrato = lato × 4 = 5 × 4 = 20 cm!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "geo_2", topicId = MathTopicId.GEOMETRY,
            prompt = "Un rettangolo è lungo 6 quadretti e alto 3. Qual è la sua area?",
            visualHint = "Area del rettangolo = base × altezza.",
            options = listOf("9 quadretti", "18 quadretti", "12 quadretti", "16 quadretti"), correctIndex = 1,
            explanation = "6 × 3 = 18 quadretti di area!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "geo_3", topicId = MathTopicId.GEOMETRY,
            prompt = "Quanti lati ha un triangolo?",
            visualHint = "La parola TRI-angolo contiene il numero 3!",
            options = listOf("2", "3", "4", "5"), correctIndex = 1,
            explanation = "Ogni triangolo ha sempre 3 lati e 3 angoli!", difficultyGrade = 1
        ),
        QuizQuestion(
            id = "geo_4", topicId = MathTopicId.GEOMETRY,
            prompt = "Cosa misura il perimetro di una figura?",
            visualHint = "Pensa al recinto attorno a un prato.",
            options = listOf("Lo spazio interno", "Il contorno esterno", "Il peso della figura", "Il numero di colori"), correctIndex = 1,
            explanation = "Il perimetro è la misura totale di tutto il contorno della figura!", difficultyGrade = 3
        ),
        QuizQuestion(
            id = "geo_5", topicId = MathTopicId.GEOMETRY,
            prompt = "Un rettangolo ha lati lunghi 4 cm e 2 cm. Quanto vale il perimetro?",
            visualHint = "Somma tutti e quattro i lati: 4 + 2 + 4 + 2.",
            options = listOf("6 cm", "8 cm", "10 cm", "12 cm"), correctIndex = 3,
            explanation = "4 + 2 + 4 + 2 = 12 cm!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "geo_6", topicId = MathTopicId.GEOMETRY,
            prompt = "Quale figura NON ha angoli né lati dritti?",
            visualHint = "Pensa alla forma di una ruota o del Sole!",
            options = listOf("Quadrato", "Cerchio", "Triangolo", "Rettangolo"), correctIndex = 1,
            explanation = "Il cerchio ha una linea curva chiusa senza spigoli!", difficultyGrade = 1
        )
    )

    fun questionsForTopic(topicId: MathTopicId, limit: Int = 5): List<QuizQuestion> =
        questionBank.filter { it.topicId == topicId }.shuffled().take(limit)

    fun mixedChallengeQuestions(limit: Int = 6): List<QuizQuestion> =
        questionBank.shuffled().take(limit)

    fun topicById(topicId: MathTopicId): MathTopic =
        topics.firstOrNull { it.topicId == topicId } ?: topics.first()

    fun levelForXp(xp: Int): Pair<Int, String> = when {
        xp < 100 -> 1 to "Apprendista Curioso"
        xp < 250 -> 2 to "Esploratore dei Numeri"
        xp < 500 -> 3 to "Mago delle Tabelline"
        xp < 900 -> 4 to "Campione di MateMagica"
        else -> 5 to "Gran Maestro Stellare"
    }
}
