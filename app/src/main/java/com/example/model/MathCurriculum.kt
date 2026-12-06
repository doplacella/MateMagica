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
            gradeRange = "1ª - 5ª Primaria",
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
            gradeRange = "2ª - 5ª Primaria",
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
            gradeRange = "3ª - 5ª Primaria",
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
            gradeRange = "3ª - 5ª Primaria",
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
            gradeRange = "1ª - 5ª Primaria",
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
        QuizQuestion(
            id = "add_7", topicId = MathTopicId.ADDITION,
            prompt = "Quanto fa 248 + 175?",
            visualHint = "Somma le centinaia (200+100), poi le decine (40+70) e le unità (8+5).",
            options = listOf("413", "423", "323", "433"), correctIndex = 1,
            explanation = "200 + 100 = 300, 40 + 70 = 110, 8 + 5 = 13. Totale: 300 + 110 + 13 = 423!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "add_8", topicId = MathTopicId.ADDITION,
            prompt = "Quanto fa 500 - 168?",
            visualHint = "Togli 100 da 500 (= 400), poi togli 60 (= 340) e infine 8.",
            options = listOf("332", "342", "338", "432"), correctIndex = 0,
            explanation = "500 - 100 = 400, 400 - 60 = 340, 340 - 8 = 332!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "add_9", topicId = MathTopicId.ADDITION,
            prompt = "Completa l'uguaglianza: 145 + ___ = 320",
            visualHint = "Per trovare il numero mancante fai la sottrazione inversa: 320 - 145.",
            options = listOf("165", "175", "185", "225"), correctIndex = 1,
            explanation = "320 - 145 = 175. Infatti 145 + 175 = 320!", difficultyGrade = 5
        ),
        QuizQuestion(
            id = "add_10", topicId = MathTopicId.ADDITION,
            prompt = "Marco paga con 20 € un libro da 12 € e una matita da 3 €. Quanto riceve di resto?",
            visualHint = "Prima somma quanto spende (12 + 3), poi togli il totale da 20 €.",
            options = listOf("4 €", "5 €", "6 €", "8 €"), correctIndex = 1,
            explanation = "Spesa totale: 12 + 3 = 15 €. Resto: 20 - 15 = 5 €!", difficultyGrade = 5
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
        QuizQuestion(
            id = "mul_7", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Quanto fa 14 × 6?",
            visualHint = "Spezza 14 in 10 + 4: fai (10 × 6) + (4 × 6).",
            options = listOf("74", "84", "86", "94"), correctIndex = 1,
            explanation = "10 × 6 = 60 e 4 × 6 = 24. Insieme fanno 60 + 24 = 84!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "mul_8", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Quanto fa 25 × 4?",
            visualHint = "Due volte 25 fa 50... quindi 4 volte 25 fa il doppio di 50!",
            options = listOf("75", "90", "100", "125"), correctIndex = 2,
            explanation = "25 × 2 = 50, e 50 × 2 = 100!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "mul_9", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Calcola rispettando l'ordine delle operazioni: 5 × 6 + 12 = ?",
            visualHint = "Si fa sempre prima la moltiplicazione (5 × 6) e poi l'addizione (+ 12)!",
            options = listOf("42", "90", "40", "32"), correctIndex = 0,
            explanation = "Prima 5 × 6 = 30, poi 30 + 12 = 42!", difficultyGrade = 5
        ),
        QuizQuestion(
            id = "mul_10", topicId = MathTopicId.MULTIPLICATION,
            prompt = "Una scatola contiene 18 pennarelli. Quanti pennarelli ci sono in 5 scatole?",
            visualHint = "Calcola 18 × 5 (oppure fai 18 × 10 e poi dividi a metà).",
            options = listOf("80", "85", "90", "95"), correctIndex = 2,
            explanation = "10 × 5 = 50 e 8 × 5 = 40. Insieme fanno 50 + 40 = 90 pennarelli!", difficultyGrade = 5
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
        QuizQuestion(
            id = "div_7", topicId = MathTopicId.DIVISION,
            prompt = "Quanto fa 72 ÷ 6?",
            visualHint = "Spezza 72 in 60 + 12: fai (60 ÷ 6) + (12 ÷ 6).",
            options = listOf("11", "12", "13", "14"), correctIndex = 1,
            explanation = "60 ÷ 6 = 10 e 12 ÷ 6 = 2. Quindi 72 ÷ 6 = 12!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "div_8", topicId = MathTopicId.DIVISION,
            prompt = "Quanto fa 450 ÷ 10?",
            visualHint = "Quando dividi per 10 un numero che finisce con 0, basta togliere uno zero!",
            options = listOf("4500", "45", "40", "5"), correctIndex = 1,
            explanation = "450 ÷ 10 = 45 perché 45 × 10 = 450!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "div_9", topicId = MathTopicId.DIVISION,
            prompt = "Dividi 47 figurine tra 6 amici in parti uguali. Quante a ciascuno e qual è il resto?",
            visualHint = "Trova il multiplo di 6 più vicino a 47 senza superarlo: 6 × 7 = 42.",
            options = listOf("7 ciascuno, resto 5", "8 ciascuno, resto 1", "7 ciascuno, resto 3", "6 ciascuno, resto 5"), correctIndex = 0,
            explanation = "6 × 7 = 42 figurine distribuite, e 47 - 42 = 5 figurine di resto!", difficultyGrade = 5
        ),
        QuizQuestion(
            id = "div_10", topicId = MathTopicId.DIVISION,
            prompt = "Quanto fa 125 ÷ 5?",
            visualHint = "Dividi prima 100 ÷ 5 (= 20) e poi 25 ÷ 5 (= 5).",
            options = listOf("15", "20", "25", "35"), correctIndex = 2,
            explanation = "100 ÷ 5 = 20 e 25 ÷ 5 = 5. Sommando ottieni 25!", difficultyGrade = 5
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
        QuizQuestion(
            id = "frac_7", topicId = MathTopicId.FRACTIONS,
            prompt = "Quanto fa 3/4 di 20 caramelle?",
            visualHint = "Prima dividi 20 per il denominatore 4 (= 5), poi moltiplica per il numeratore 3!",
            options = listOf("10 caramelle", "12 caramelle", "15 caramelle", "16 caramelle"), correctIndex = 2,
            explanation = "1/4 di 20 è 20 ÷ 4 = 5 caramelle. Quindi 3/4 sono 5 × 3 = 15 caramelle!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "frac_8", topicId = MathTopicId.FRACTIONS,
            prompt = "Tra 3/4 e 2/3, quale frazione è più grande?",
            visualHint = "Trasforma entrambe in dodicesimi: 3/4 = 9/12 e 2/3 = 8/12.",
            options = listOf("3/4", "2/3", "Sono uguali", "Dipende dalla pizza"), correctIndex = 0,
            explanation = "Portando allo stesso denominatore 12, 9/12 è maggiore di 8/12: vince 3/4!", difficultyGrade = 5
        ),
        QuizQuestion(
            id = "frac_9", topicId = MathTopicId.FRACTIONS,
            prompt = "Quale frazione è equivalente a 2/3?",
            visualHint = "Moltiplica sia il numeratore che il denominatore per lo stesso numero (es. × 2).",
            options = listOf("3/4", "4/6", "2/6", "4/9"), correctIndex = 1,
            explanation = "Moltiplicando 2 × 2 = 4 e 3 × 2 = 6 ottieni 4/6, che vale esattamente come 2/3!", difficultyGrade = 5
        ),
        QuizQuestion(
            id = "frac_10", topicId = MathTopicId.FRACTIONS,
            prompt = "Hai bevuto 3/8 di una borraccia d'acqua. Che frazione manca per completare l'intero?",
            visualHint = "L'intero è 8/8. Quanto fa 8/8 - 3/8?",
            options = listOf("4/8", "5/8", "6/8", "3/8"), correctIndex = 1,
            explanation = "8/8 - 3/8 = 5/8: manca ancora cinque ottavi!", difficultyGrade = 4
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
        ),
        QuizQuestion(
            id = "geo_7", topicId = MathTopicId.GEOMETRY,
            prompt = "Un triangolo equilatero ha il perimetro di 27 cm. Quanto misura ogni lato?",
            visualHint = "Nel triangolo equilatero tutti i 3 lati sono uguali: fai 27 ÷ 3.",
            options = listOf("7 cm", "8 cm", "9 cm", "12 cm"), correctIndex = 2,
            explanation = "27 cm ÷ 3 lati = 9 cm per ciascun lato!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "geo_8", topicId = MathTopicId.GEOMETRY,
            prompt = "Un rettangolo ha l'area di 48 cm² e la base di 8 cm. Quanto misura l'altezza?",
            visualHint = "Area = base × altezza, quindi altezza = Area ÷ base!",
            options = listOf("5 cm", "6 cm", "7 cm", "8 cm"), correctIndex = 1,
            explanation = "48 ÷ 8 = 6 cm di altezza!", difficultyGrade = 5
        ),
        QuizQuestion(
            id = "geo_9", topicId = MathTopicId.GEOMETRY,
            prompt = "Quanto misura un angolo retto (come l'angolo di un foglio)?",
            visualHint = "È un quarto di un giro completo da 360°.",
            options = listOf("45°", "60°", "90°", "180°"), correctIndex = 2,
            explanation = "L'angolo retto misura esattamente 90°!", difficultyGrade = 4
        ),
        QuizQuestion(
            id = "geo_10", topicId = MathTopicId.GEOMETRY,
            prompt = "Un campo quadrato ha il perimetro di 36 m. Qual è la sua area?",
            visualHint = "Prima trova il lato (36 ÷ 4 = 9 m), poi calcola l'area (lato × lato)!",
            options = listOf("18 m²", "36 m²", "72 m²", "81 m²"), correctIndex = 3,
            explanation = "Lato = 36 ÷ 4 = 9 m. Area = 9 × 9 = 81 m²!", difficultyGrade = 5
        )
    )

    fun questionsForTopic(topicId: MathTopicId, limit: Int = 5): List<QuizQuestion> {
        val all = questionBank.filter { it.topicId == topicId }
        val base = all.filter { it.difficultyGrade <= 3 }.shuffled()
        val challenge = all.filter { it.difficultyGrade >= 4 }.shuffled()
        val picked = (base.take(limit / 2 + 1) + challenge.take(limit / 2)).toMutableList()
        if (picked.size < limit) {
            picked += (all - picked.toSet()).shuffled().take(limit - picked.size)
        }
        return picked.take(limit).sortedBy { it.difficultyGrade }
    }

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
