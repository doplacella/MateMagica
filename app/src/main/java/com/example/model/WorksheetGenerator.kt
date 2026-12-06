package com.example.model

import com.example.ui.screens.games.GameDifficulty
import kotlin.random.Random

enum class WorksheetSourceKind {
    TOPIC,
    GAME
}

enum class WorksheetSourceId(
    val id: String,
    val title: String,
    val kind: WorksheetSourceKind,
    val doodleTheme: WorksheetDoodleTheme
) {
    // 5 Curriculum Topics
    TOPIC_ADDITION("topic_addition", "Addizioni e Sottrazioni", WorksheetSourceKind.TOPIC, WorksheetDoodleTheme.STARS),
    TOPIC_MULTIPLICATION("topic_multiplication", "Moltiplicazioni e Tabelline", WorksheetSourceKind.TOPIC, WorksheetDoodleTheme.STARS),
    TOPIC_DIVISION("topic_division", "Divisioni in Parti Uguali", WorksheetSourceKind.TOPIC, WorksheetDoodleTheme.CLOUDS),
    TOPIC_FRACTIONS("topic_fractions", "Il Mondo delle Frazioni", WorksheetSourceKind.TOPIC, WorksheetDoodleTheme.PIZZA),
    TOPIC_GEOMETRY("topic_geometry", "Geometria: Forme e Aree", WorksheetSourceKind.TOPIC, WorksheetDoodleTheme.SHAPES),

    // 6 Mini-Games
    GAME_STAR_CATCHER("game_star_catcher", "Caccia alle Stelle", WorksheetSourceKind.GAME, WorksheetDoodleTheme.STARS),
    GAME_MAGIC_BALANCE("game_magic_balance", "Bilancia delle Frazioni", WorksheetSourceKind.GAME, WorksheetDoodleTheme.PIZZA),
    GAME_NUMBER_SEQUENCE("game_number_sequence", "Catena Magica (Sequenze)", WorksheetSourceKind.GAME, WorksheetDoodleTheme.CLOUDS),
    GAME_MYSTERY_NUMBER("game_mystery_number", "Numero Misterioso", WorksheetSourceKind.GAME, WorksheetDoodleTheme.CLOUDS),
    GAME_GEOMETRY_LAB("game_geometry_lab", "Architetto Geometrico", WorksheetSourceKind.GAME, WorksheetDoodleTheme.SHAPES),
    GAME_MARKET_CHANGE("game_market_change", "Spesa al Mercatino", WorksheetSourceKind.GAME, WorksheetDoodleTheme.COINS)
}

enum class WorksheetDoodleTheme {
    STARS,
    CLOUDS,
    PIZZA,
    SHAPES,
    COINS
}

enum class WorksheetFigureType {
    NONE,
    FRACTION_BAR,
    SQUARE,
    RECTANGLE,
    TRIANGLE,
    RIGHT_ANGLE
}

data class WorksheetFigure(
    val type: WorksheetFigureType,
    val label: String = "",
    val numerator: Int = 1,
    val denominator: Int = 4
)

data class WorksheetExercise(
    val number: Int,
    val prompt: String,
    val answerSpaceHint: String,
    val solution: String,
    val figure: WorksheetFigure = WorksheetFigure(WorksheetFigureType.NONE)
)

data class PrintableWorksheet(
    val source: WorksheetSourceId,
    val difficulty: GameDifficulty,
    val title: String,
    val instructions: String,
    val coloringPrompt: String,
    val exercises: List<WorksheetExercise>,
    val seedNumber: Int
)

object WorksheetGenerator {

    fun generate(
        source: WorksheetSourceId,
        difficulty: GameDifficulty,
        seedNumber: Int = Random.nextInt(1, 9999)
    ): PrintableWorksheet {
        val rng = Random(System.nanoTime() xor seedNumber.toLong())
        val exercises = when (source) {
            WorksheetSourceId.TOPIC_ADDITION -> generateAdditionSheet(difficulty, rng)
            WorksheetSourceId.TOPIC_MULTIPLICATION -> generateMultiplicationSheet(difficulty, rng)
            WorksheetSourceId.TOPIC_DIVISION -> generateDivisionSheet(difficulty, rng)
            WorksheetSourceId.TOPIC_FRACTIONS -> generateFractionSheet(difficulty, rng)
            WorksheetSourceId.TOPIC_GEOMETRY -> generateGeometrySheet(difficulty, rng)
            WorksheetSourceId.GAME_STAR_CATCHER -> generateStarCatcherSheet(difficulty, rng)
            WorksheetSourceId.GAME_MAGIC_BALANCE -> generateBalanceSheet(difficulty, rng)
            WorksheetSourceId.GAME_NUMBER_SEQUENCE -> generateSequenceSheet(difficulty, rng)
            WorksheetSourceId.GAME_MYSTERY_NUMBER -> generateMysterySheet(difficulty, rng)
            WorksheetSourceId.GAME_GEOMETRY_LAB -> generateGeometrySheet(difficulty, rng)
            WorksheetSourceId.GAME_MARKET_CHANGE -> generateMarketSheet(difficulty, rng)
        }

        val instructions = when (source) {
            WorksheetSourceId.TOPIC_FRACTIONS -> "Osserva ogni frazione, colora le parti richieste e scrivi il risultato."
            WorksheetSourceId.GAME_MAGIC_BALANCE -> "Inserisci il simbolo corretto (<, =, >) tra le due quantità e colora i disegni."
            WorksheetSourceId.GAME_NUMBER_SEQUENCE -> "Scopri la regola di ogni catena magica e scrivi il numero mancante."
            WorksheetSourceId.GAME_MYSTERY_NUMBER -> "Trova il valore del numero misterioso al posto del punto interrogativo."
            WorksheetSourceId.TOPIC_GEOMETRY,
            WorksheetSourceId.GAME_GEOMETRY_LAB -> "Calcola perimetri, aree o angoli e poi colora tutte le figure geometriche!"
            WorksheetSourceId.GAME_MARKET_CHANGE -> "Calcola il totale della spesa e il resto esatto in Euro, poi colora le monete!"
            else -> "Risolvi le operazioni con calma e colora una stellina per ogni esercizio completato!"
        }

        val coloringPrompt = when (source.doodleTheme) {
            WorksheetDoodleTheme.STARS -> "Colora tutte le stelline e la cornicetta a nuvoletta alla fine della scheda!"
            WorksheetDoodleTheme.PIZZA -> "Colora gli spicchi delle frazioni e le decorazioni con i tuoi colori preferiti!"
            WorksheetDoodleTheme.SHAPES -> "Colora le forme geometriche di colori diversi dopo aver fatto i calcoli!"
            WorksheetDoodleTheme.COINS -> "Colora le monete, i cartellini dei prezzi e la cornicetta!"
            WorksheetDoodleTheme.CLOUDS -> "Colora le nuvolette e le stelline premio quando finisci la scheda!"
        }

        val kindTag = if (source.kind == WorksheetSourceKind.TOPIC) "Argomento" else "Mini Gioco"
        return PrintableWorksheet(
            source = source,
            difficulty = difficulty,
            title = "$kindTag: ${source.title}",
            instructions = instructions,
            coloringPrompt = coloringPrompt,
            exercises = exercises,
            seedNumber = seedNumber
        )
    }

    private fun generateAdditionSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(8) { idx ->
            val n = idx + 1
            when (difficulty) {
                GameDifficulty.FACILE -> {
                    val a = rng.nextInt(4, 22)
                    val b = rng.nextInt(2, 14)
                    if (idx % 2 == 0) {
                        WorksheetExercise(n, "$a + $b =", "______", "${a + b}")
                    } else {
                        val total = a + b
                        WorksheetExercise(n, "$total - $b =", "______", "$a")
                    }
                }
                GameDifficulty.MEDIO -> {
                    val a = rng.nextInt(25, 95)
                    val b = rng.nextInt(14, 65)
                    if (idx % 2 == 0) {
                        WorksheetExercise(n, "$a + $b =", "______", "${a + b}")
                    } else {
                        val total = a + b
                        WorksheetExercise(n, "$total - $b =", "______", "$a")
                    }
                }
                GameDifficulty.SFIDA -> when (idx % 3) {
                    0 -> {
                        val a = rng.nextInt(135, 480)
                        val b = rng.nextInt(75, 290)
                        WorksheetExercise(n, "$a + $b =", "______", "${a + b}")
                    }
                    1 -> {
                        val whole = listOf(300, 400, 500, 800, 1000).random(rng)
                        val sub = rng.nextInt(68, 245)
                        WorksheetExercise(n, "$whole - $sub =", "______", "${whole - sub}")
                    }
                    else -> {
                        val a = rng.nextInt(30, 80)
                        val b = rng.nextInt(20, 60)
                        val c = rng.nextInt(10, 35)
                        WorksheetExercise(n, "$a + $b - $c =", "______", "${a + b - c}")
                    }
                }
            }
        }
    }

    private fun generateMultiplicationSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(8) { idx ->
            val n = idx + 1
            when (difficulty) {
                GameDifficulty.FACILE -> {
                    val a = rng.nextInt(2, 6)
                    val b = rng.nextInt(2, 10)
                    WorksheetExercise(n, "$a × $b =", "______", "${a * b}")
                }
                GameDifficulty.MEDIO -> {
                    val a = rng.nextInt(4, 10)
                    val b = rng.nextInt(3, 11)
                    WorksheetExercise(n, "$a × $b =", "______", "${a * b}")
                }
                GameDifficulty.SFIDA -> when (idx % 3) {
                    0 -> {
                        val a = rng.nextInt(12, 29)
                        val b = rng.nextInt(3, 9)
                        WorksheetExercise(n, "$a × $b =", "______", "${a * b}")
                    }
                    1 -> {
                        val a = rng.nextInt(3, 9)
                        val b = rng.nextInt(3, 9)
                        val c = rng.nextInt(6, 25)
                        WorksheetExercise(n, "$a × $b + $c =", "______", "${a * b + c}")
                    }
                    else -> {
                        val a = rng.nextInt(14, 85)
                        val mult = listOf(10, 100).random(rng)
                        WorksheetExercise(n, "$a × $mult =", "______", "${a * mult}")
                    }
                }
            }
        }
    }

    private fun generateDivisionSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(8) { idx ->
            val n = idx + 1
            when (difficulty) {
                GameDifficulty.FACILE -> {
                    val d = rng.nextInt(2, 6)
                    val q = rng.nextInt(2, 9)
                    WorksheetExercise(n, "${d * q} ÷ $d =", "______", "$q")
                }
                GameDifficulty.MEDIO -> {
                    val d = rng.nextInt(3, 10)
                    val q = rng.nextInt(3, 12)
                    WorksheetExercise(n, "${d * q} ÷ $d =", "______", "$q")
                }
                GameDifficulty.SFIDA -> when (idx % 3) {
                    0 -> {
                        val d = listOf(3, 4, 5, 6, 8).random(rng)
                        val q = rng.nextInt(12, 26)
                        WorksheetExercise(n, "${d * q} ÷ $d =", "______", "$q")
                    }
                    1 -> {
                        val d = rng.nextInt(4, 9)
                        val q = rng.nextInt(4, 10)
                        val r = rng.nextInt(1, d)
                        WorksheetExercise(
                            n,
                            "${d * q + r} ÷ $d = ____ (resto ____)",
                            "",
                            "$q resto $r"
                        )
                    }
                    else -> {
                        val q = rng.nextInt(18, 95)
                        WorksheetExercise(n, "${q * 10} ÷ 10 =", "______", "$q")
                    }
                }
            }
        }
    }

    private fun generateFractionSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(6) { idx ->
            val n = idx + 1
            when (difficulty) {
                GameDifficulty.FACILE -> {
                    val denom = listOf(2, 3, 4, 5).random(rng)
                    val num = rng.nextInt(1, denom)
                    WorksheetExercise(
                        n,
                        "Colora $num/$denom della barra e scrivi quante parti restano bianche:",
                        "____/$denom",
                        "${denom - num}/$denom",
                        WorksheetFigure(WorksheetFigureType.FRACTION_BAR, "$num/$denom", 0, denom)
                    )
                }
                GameDifficulty.MEDIO -> {
                    val denom = listOf(4, 5, 6, 8).random(rng)
                    val num = rng.nextInt(1, denom)
                    val unit = rng.nextInt(2, 6)
                    val total = denom * unit
                    WorksheetExercise(
                        n,
                        "Colora $num/$denom e calcola: quanto vale $num/$denom di $total?",
                        "______",
                        "${num * unit}",
                        WorksheetFigure(WorksheetFigureType.FRACTION_BAR, "$num/$denom", 0, denom)
                    )
                }
                GameDifficulty.SFIDA -> {
                    if (idx % 2 == 0) {
                        val denom = listOf(4, 5, 6, 8).random(rng)
                        val num = rng.nextInt(2, denom)
                        val unit = rng.nextInt(4, 11)
                        val total = denom * unit
                        WorksheetExercise(
                            n,
                            "Calcola $num/$denom di $total (e colora la barra):",
                            "______",
                            "${num * unit}",
                            WorksheetFigure(WorksheetFigureType.FRACTION_BAR, "$num/$denom", 0, denom)
                        )
                    } else {
                        val denom = listOf(6, 8, 10).random(rng)
                        val num = rng.nextInt(2, denom - 1)
                        WorksheetExercise(
                            n,
                            "Completa all'intero: $num/$denom + ____/$denom = 1",
                            "",
                            "${denom - num}/$denom",
                            WorksheetFigure(WorksheetFigureType.FRACTION_BAR, "$num/$denom", num, denom)
                        )
                    }
                }
            }
        }
    }

    private fun generateGeometrySheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(6) { idx ->
            val n = idx + 1
            when (difficulty) {
                GameDifficulty.FACILE -> when (idx % 3) {
                    0 -> {
                        val side = rng.nextInt(2, 8)
                        WorksheetExercise(
                            n,
                            "Quadrato di lato $side cm. Calcola il perimetro e colora:",
                            "____ cm",
                            "${side * 4} cm",
                            WorksheetFigure(WorksheetFigureType.SQUARE, "l = $side cm")
                        )
                    }
                    1 -> {
                        val side = rng.nextInt(3, 9)
                        WorksheetExercise(
                            n,
                            "Triangolo con 3 lati uguali da $side cm. Perimetro:",
                            "____ cm",
                            "${side * 3} cm",
                            WorksheetFigure(WorksheetFigureType.TRIANGLE, "l = $side cm")
                        )
                    }
                    else -> {
                        val b = rng.nextInt(4, 9)
                        val h = rng.nextInt(2, 5)
                        WorksheetExercise(
                            n,
                            "Rettangolo di lati $b cm e $h cm. Calcola il perimetro:",
                            "____ cm",
                            "${(b + h) * 2} cm",
                            WorksheetFigure(WorksheetFigureType.RECTANGLE, "${b}x${h} cm")
                        )
                    }
                }
                GameDifficulty.MEDIO -> when (idx % 3) {
                    0 -> {
                        val side = rng.nextInt(4, 11)
                        WorksheetExercise(
                            n,
                            "Quadrato di lato $side cm. Calcola Area e Perimetro:",
                            "A=___ P=___",
                            "A=${side * side} cm², P=${side * 4} cm",
                            WorksheetFigure(WorksheetFigureType.SQUARE, "l = $side cm")
                        )
                    }
                    1 -> {
                        val b = rng.nextInt(5, 12)
                        val h = rng.nextInt(3, 8)
                        WorksheetExercise(
                            n,
                            "Rettangolo base $b cm, altezza $h cm. Qual è l'Area?",
                            "____ cm²",
                            "${b * h} cm²",
                            WorksheetFigure(WorksheetFigureType.RECTANGLE, "${b}x${h} cm")
                        )
                    }
                    else -> {
                        WorksheetExercise(
                            n,
                            "Quanti gradi misura l'angolo retto disegnato qui?",
                            "____°",
                            "90°",
                            WorksheetFigure(WorksheetFigureType.RIGHT_ANGLE, "Angolo")
                        )
                    }
                }
                GameDifficulty.SFIDA -> when (idx % 3) {
                    0 -> {
                        val side = rng.nextInt(5, 13)
                        val perim = side * 4
                        WorksheetExercise(
                            n,
                            "Quadrato con Perimetro = $perim cm. Trova lato e Area:",
                            "l=___ A=___",
                            "l=$side cm, A=${side * side} cm²",
                            WorksheetFigure(WorksheetFigureType.SQUARE, "P = $perim cm")
                        )
                    }
                    1 -> {
                        val b = rng.nextInt(6, 12)
                        val h = rng.nextInt(4, 9)
                        val area = b * h
                        WorksheetExercise(
                            n,
                            "Rettangolo Area = $area cm², base = $b cm. Trova l'altezza:",
                            "h = ____ cm",
                            "$h cm",
                            WorksheetFigure(WorksheetFigureType.RECTANGLE, "A=$area cm²")
                        )
                    }
                    else -> {
                        val base = rng.nextInt(4, 10)
                        val obliquo = rng.nextInt(5, 11)
                        val perim = base + obliquo * 2
                        WorksheetExercise(
                            n,
                            "Triangolo isoscele: base $base cm, perimetro $perim cm. Lato obliquo?",
                            "____ cm",
                            "$obliquo cm",
                            WorksheetFigure(WorksheetFigureType.TRIANGLE, "P=$perim cm")
                        )
                    }
                }
            }
        }
    }

    private fun generateStarCatcherSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        val addPart = generateAdditionSheet(difficulty, rng).take(3)
        val mulPart = generateMultiplicationSheet(difficulty, rng).take(3)
        val divPart = generateDivisionSheet(difficulty, rng).take(2)
        return (addPart + mulPart + divPart).mapIndexed { index, ex ->
            ex.copy(number = index + 1)
        }
    }

    private fun generateBalanceSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        val pairs = when (difficulty) {
            GameDifficulty.FACILE -> listOf(
                Triple("1/2", "1/4", ">"),
                Triple("1/3", "2/3", "<"),
                Triple("2/4", "1/2", "="),
                Triple("3/4", "1/4", ">"),
                Triple("4/4", "1", "="),
                Triple("2/5", "4/5", "<"),
                Triple("5/6", "3/6", ">")
            )
            GameDifficulty.MEDIO -> listOf(
                Triple("3/4", "1/2", ">"),
                Triple("2/3", "1/2", ">"),
                Triple("3/6", "1/2", "="),
                Triple("3/4", "5/8", ">"),
                Triple("2/5", "3/5", "<"),
                Triple("6/6", "3/3", "="),
                Triple("5/8", "7/8", "<")
            )
            GameDifficulty.SFIDA -> listOf(
                Triple("3/4", "2/3", ">"),
                Triple("5/8", "1/2", ">"),
                Triple("4/6", "2/3", "="),
                Triple("7/10", "3/5", ">"),
                Triple("3/4 di 12", "2/3 di 15", "<"),
                Triple("1 - 3/8", "5/8", "="),
                Triple("4/5", "7/8", "<")
            )
        }.shuffled(rng).take(6)

        return pairs.mapIndexed { idx, (left, right, symbol) ->
            WorksheetExercise(
                number = idx + 1,
                prompt = "Confronta (<, =, >):    $left   ( ___ )   $right",
                answerSpaceHint = "",
                solution = "$left $symbol $right"
            )
        }
    }

    private fun generateSequenceSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(6) { idx ->
            val missing = rng.nextInt(1, 5)
            val (seq, rule) = when (difficulty) {
                GameDifficulty.FACILE -> {
                    val step = listOf(2, 3, 5, 10).random(rng)
                    val start = rng.nextInt(2, 20)
                    List(5) { start + it * step } to "+$step"
                }
                GameDifficulty.MEDIO -> {
                    if (idx % 2 == 0) {
                        val step = listOf(6, 7, 8, 12, 15).random(rng)
                        val start = rng.nextInt(8, 40)
                        List(5) { start + it * step } to "+$step"
                    } else {
                        val start = listOf(2, 3, 4, 5).random(rng)
                        List(5) { i -> start * (1 shl i) } to "×2"
                    }
                }
                GameDifficulty.SFIDA -> {
                    when (idx % 3) {
                        0 -> {
                            val base = rng.nextInt(4, 15)
                            val d = listOf(2, 3, 5).random(rng)
                            val list = mutableListOf(base)
                            for (i in 1..4) list += list.last() + i * d
                            list to "+$d crescente"
                        }
                        1 -> {
                            val step = listOf(-15, -18, -25).random(rng)
                            val start = rng.nextInt(160, 280)
                            List(5) { start + it * step } to "$step"
                        }
                        else -> {
                            val start = listOf(2, 3, 4).random(rng)
                            val list = mutableListOf(start)
                            for (i in 1..4) list += list.last() * 3
                            list to "×3"
                        }
                    }
                }
            }
            val ans = seq[missing]
            val line = seq.mapIndexed { i, v -> if (i == missing) "[ ___ ]" else "$v" }.joinToString("  •  ")
            WorksheetExercise(
                number = idx + 1,
                prompt = line,
                answerSpaceHint = "(Regola: ____)",
                solution = "$ans ($rule)"
            )
        }
    }

    private fun generateMysterySheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(7) { idx ->
            val n = idx + 1
            when (difficulty) {
                GameDifficulty.FACILE -> when (idx % 3) {
                    0 -> {
                        val a = rng.nextInt(5, 18)
                        val x = rng.nextInt(3, 14)
                        WorksheetExercise(n, "$a + ? = ${a + x}", "? = ____", "$x")
                    }
                    1 -> {
                        val ans = rng.nextInt(4, 15)
                        val x = rng.nextInt(3, 12)
                        WorksheetExercise(n, "${ans + x} - ? = $ans", "? = ____", "$x")
                    }
                    else -> {
                        val a = rng.nextInt(2, 6)
                        val x = rng.nextInt(2, 10)
                        WorksheetExercise(n, "? × $a = ${a * x}", "? = ____", "$x")
                    }
                }
                GameDifficulty.MEDIO -> when (idx % 3) {
                    0 -> {
                        val a = rng.nextInt(25, 75)
                        val x = rng.nextInt(15, 55)
                        WorksheetExercise(n, "$a + ? = ${a + x}", "? = ____", "$x")
                    }
                    1 -> {
                        val a = rng.nextInt(4, 10)
                        val x = rng.nextInt(4, 11)
                        WorksheetExercise(n, "? × $a = ${a * x}", "? = ____", "$x")
                    }
                    else -> {
                        val d = rng.nextInt(3, 10)
                        val q = rng.nextInt(3, 10)
                        WorksheetExercise(n, "${d * q} ÷ ? = $q", "? = ____", "$d")
                    }
                }
                GameDifficulty.SFIDA -> when (idx % 3) {
                    0 -> {
                        val a = rng.nextInt(115, 250)
                        val x = rng.nextInt(65, 180)
                        WorksheetExercise(n, "$a + ? = ${a + x}", "? = ____", "$x")
                    }
                    1 -> {
                        val f = rng.nextInt(4, 9)
                        val x = rng.nextInt(12, 24)
                        WorksheetExercise(n, "? × $f = ${f * x}", "? = ____", "$x")
                    }
                    else -> {
                        val denom = listOf(3, 4, 5).random(rng)
                        val num = rng.nextInt(2, denom)
                        val unit = rng.nextInt(3, 10)
                        val total = denom * unit
                        WorksheetExercise(n, "$num/$denom di $total = ?", "? = ____", "${num * unit}")
                    }
                }
            }
        }
    }

    private fun generateMarketSheet(difficulty: GameDifficulty, rng: Random): List<WorksheetExercise> {
        return List(6) { idx ->
            val n = idx + 1
            when (difficulty) {
                GameDifficulty.FACILE -> {
                    val a = rng.nextInt(2, 6)
                    val b = rng.nextInt(1, 5)
                    val paid = 10
                    val change = paid - (a + b)
                    WorksheetExercise(
                        n,
                        "Compri una matita ($a €) e un quaderno ($b €). Paghi con $paid €. Resto?",
                        "____ €",
                        "$change €"
                    )
                }
                GameDifficulty.MEDIO -> {
                    val a = rng.nextInt(6, 14)
                    val b = rng.nextInt(4, 11)
                    val total = a + b
                    val paid = if (total < 20) 20 else 50
                    WorksheetExercise(
                        n,
                        "Compri un libro ($a €) e un astuccio ($b €). Paghi con $paid €. Resto?",
                        "____ €",
                        "${paid - total} €"
                    )
                }
                GameDifficulty.SFIDA -> {
                    if (idx % 2 == 0) {
                        val qty = rng.nextInt(2, 5)
                        val unit = rng.nextInt(3, 7)
                        val extra = rng.nextInt(4, 11)
                        val total = qty * unit + extra
                        val paid = if (total < 20) 20 else 50
                        WorksheetExercise(
                            n,
                            "Compri $qty scatole da $unit € e uno zaino da $extra €. Paghi $paid €. Resto?",
                            "____ €",
                            "${paid - total} €"
                        )
                    } else {
                        val centsA = rng.nextInt(5, 14) * 50
                        val centsB = rng.nextInt(4, 10) * 50
                        val change = 2000 - (centsA + centsB)
                        WorksheetExercise(
                            n,
                            "Gelato (${formatEuro(centsA)}) + Merenda (${formatEuro(centsB)}). Paghi 20,00 €. Resto?",
                            "____ €",
                            formatEuro(change)
                        )
                    }
                }
            }
        }
    }

    private fun formatEuro(cents: Int): String {
        val euros = cents / 100
        val rem = cents % 100
        val remStr = if (rem < 10) "0$rem" else "$rem"
        return "$euros,$remStr €"
    }
}
