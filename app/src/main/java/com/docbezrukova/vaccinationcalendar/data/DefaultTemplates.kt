package com.docbezrukova.vaccinationcalendar.data

import com.docbezrukova.vaccinationcalendar.model.CalendarPlan
import com.docbezrukova.vaccinationcalendar.model.ComboPreset
import com.docbezrukova.vaccinationcalendar.model.DateUtils
import com.docbezrukova.vaccinationcalendar.model.DoctorProfile
import com.docbezrukova.vaccinationcalendar.model.InfectionRow
import com.docbezrukova.vaccinationcalendar.model.TimelineCol
import com.docbezrukova.vaccinationcalendar.model.VaccineCell
import com.docbezrukova.vaccinationcalendar.model.WizardConfig

object DefaultTemplates {

    fun getStandardCols(): List<TimelineCol> = listOf(
        TimelineCol("0d", "0–5 дн", 0, ""),
        TimelineCol("2m", "2 мес", 2, ""),
        TimelineCol("3m", "3 мес", 3, ""),
        TimelineCol("4m", "4 мес", 4, ""),
        TimelineCol("6m", "6 мес", 6, ""),
        TimelineCol("9m", "9 мес", 9, ""),
        TimelineCol("12m", "12 мес", 12, ""),
        TimelineCol("15m", "15 мес", 15, ""),
        TimelineCol("18m", "18 мес", 18, ""),
        TimelineCol("6y", "6 лет", 72, ""),
        TimelineCol("7y", "7 лет", 84, ""),
        TimelineCol("11y", "11 лет", 132, ""),
        TimelineCol("16y", "16 лет", 192, ""),
        TimelineCol("season", "Сезон", null, "Ежегодно")
    )

    fun getCatchupCols(): List<TimelineCol> = listOf(
        TimelineCol("v1", "Визит 1", null, "Старт (сейчас)"),
        TimelineCol("v2", "Визит 2", null, "+1 мес"),
        TimelineCol("v3", "Визит 3", null, "+2 мес"),
        TimelineCol("v4", "Визит 4", null, "+3–4 мес"),
        TimelineCol("v5", "Визит 5", null, "+6 мес"),
        TimelineCol("v6", "Визит 6", null, "+12 мес"),
        TimelineCol("v7", "Перед школой", null, "6–7 лет"),
        TimelineCol("v8", "Подросток", null, "11–16 лет")
    )

    fun getDefaultInfections(): List<InfectionRow> = listOf(
        InfectionRow(
            id = "bcg", section = "nat", name = "Туберкулёз", sub = "БЦЖ-М / БЦЖ",
            protects = "Тяжёлые формы туберкулёза у младенцев — туберкулёзный менингит (поражение оболочек мозга) и диссеминированный туберкулёз.",
            vaccines = "БЦЖ-М (Россия, с 3–5 суток жизни), БЦЖ (Россия / Болгария, с 3–5 суток жизни)"
        ),
        InfectionRow(
            id = "hepb", section = "nat", name = "Гепатит B", sub = "ВГВ",
            protects = "Вирусный гепатит B — инфекционное поражение печени с риском перехода в хроническую форму, цирроз и рак печени.",
            vaccines = "Эувакс B (Ю. Корея, с рождения), Регевак B (Россия, с рождения), Энджерикс B (Бельгия, с рождения); в составе Гексаксим (Франция, с 6 нед), Инфанрикс Гекса (Бельгия, с 2 мес), Эупента (Ю. Корея, с 6 нед)"
        ),
        InfectionRow(
            id = "pneumo", section = "nat", name = "Пневмококковая инфекция", sub = "В Нац. календаре РБ с 2025 г.",
            protects = "Заболевания, вызванные пневмококком (Streptococcus pneumoniae — одним из самых частых и опасных возбудителей): пневмококковая пневмония, пневмококковый острый средний отит, пневмококковый бактериальный менингит и сепсис. От отитов, пневмоний и менингитов, вызванных другими возбудителями, эта вакцина не защищает.",
            vaccines = "Превенар 13 (Ирландия / США, с 6 нед), Превенар 20 (Ирландия / США, с 6 нед), Синфлорикс (Бельгия, с 6 нед до 5 лет)"
        ),
        InfectionRow(
            id = "dtap", section = "nat", name = "Коклюш, дифтерия, столбняк", sub = "АКДС / Пентаксим / Гексаксим / Адасель",
            protects = "Коклюш (тяжёлый приступообразный кашель, особенно опасный для младенцев; с 2025 г. в РБ добавлен бустер в 6 лет), дифтерия (тяжёлое токсическое поражение горла с риском удушья, поражение сердца и нервной системы), столбняк (тяжёлые мышечные судороги из-за токсина бактерии, попадающей через раны).",
            vaccines = "Гексаксим (Франция, с 6 нед), Пентаксим (Франция, с 2 мес), Инфанрикс Гекса (Бельгия, с 2 мес), Эупента (Ю. Корея, с 6 нед), Тетраксим (Франция, с 2 мес), АКДС (Россия, с 2 мес), Адасель (Канада, с 4 лет), Бустрикс (Бельгия, с 4 лет), АД-м / АДС-м (Россия, с 6 лет)"
        ),
        InfectionRow(
            id = "hib", section = "nat", name = "Гемофильная инфекция b", sub = "ХИБ (Hib)",
            protects = "Инвазивные инфекции, вызванные именно гемофильной палочкой типа b (Hib): гнойный менингит, эпиглоттит (опасный отёк надгортанника с риском перекрытия дыхательных путей), пневмония и сепсис Hib-этиологии у детей раннего возраста.",
            vaccines = "Акт-ХИБ (Франция, с 2 мес), Хиберикс (Бельгия, с 6 нед); чаще в составе Пентаксим (Франция, с 2 мес), Гексаксим (Франция, с 6 нед), Инфанрикс Гекса (Бельгия, с 2 мес), Эупента (Ю. Корея, с 6 нед)"
        ),
        InfectionRow(
            id = "polio", section = "nat", name = "Полиомиелит", sub = "ИПВ",
            protects = "Полиомиелит — острое вирусное поражение нервной системы, которое может приводить к необратимым параличам.",
            vaccines = "Имовакс Полио (Франция, с 2 мес), Полимилекс (Нидерланды / Россия, с 2 мес); в составе Пентаксим (Франция, с 2 мес), Гексаксим (Франция, с 6 нед), Инфанрикс Гекса (Бельгия, с 2 мес), Тетраксим (Франция, с 2 мес)"
        ),
        InfectionRow(
            id = "mmr", section = "nat", name = "Корь, паротит, краснуха", sub = "КПК",
            protects = "Корь (высокозаразная вирусная инфекция с риском пневмонии и энцефалита), эпидемический паротит («свинка» — воспаление слюнных желёз, риск менингита и орхита) и краснуха (особенно опасна для плода при заражении во время беременности).",
            vaccines = "Приорикс (Бельгия, с 12 мес), Вактривир (Россия, с 12 мес), M-M-R II (США / Нидерланды, с 12 мес)"
        ),
        InfectionRow(
            id = "hpv", section = "nat", name = "ВПЧ (вирус папилломы)", sub = "Девочки 11 л — нац., мальчики — сверх",
            protects = "Онкогенные типы вируса папилломы человека — профилактика рака шейки матки, других ВПЧ-ассоциированных онкозаболеваний (а 4- и 9-валентные вакцины также защищают от аногенитальных бородавок).",
            vaccines = "Цеколин (Китай, с 9 лет; бесплатно девочкам 11 лет в РБ), Гардасил 4 (США / Нидерланды, с 9 лет), Гардасил 9 (США / Нидерланды, с 9 лет), Церварикс (Бельгия, с 9 лет)"
        ),
        InfectionRow(
            id = "flu", section = "nat", name = "Грипп", sub = "Ежегодно с 6 мес",
            protects = "Актуальные сезонные штаммы вируса гриппа A и B — снижает риск тяжёлого течения, госпитализации и осложнений (гриппозная пневмония, миокардит, отит).",
            vaccines = "Ваксигрип Тетра (Франция, с 6 мес), Инфлювак Тетра (Нидерланды, с 6 мес), Ультрикс Квадри (Россия, с 6 мес), Гриппол Плюс (Россия, с 6 мес)"
        ),
        InfectionRow(
            id = "rota", section = "extra", name = "Ротавирусная инфекция", sub = "Капли в рот · старт 6–12 нед",
            protects = "Тяжёлый ротавирусный гастроэнтерит (рвота, частая водянистая диарея) и опасное обезвоживание у малышей первого года жизни.",
            vaccines = "РотаТек (США, 3 дозы: старт строго в 6–12 нед, завершить до 32 нед), Рота-V-Эйд (Индия, 3 дозы: с 6 нед, завершить до 24 мес)"
        ),
        InfectionRow(
            id = "menacwy", section = "extra", name = "Менингококк A, C, W, Y", sub = "МенКвадфи / Менактра / Нименрикс",
            protects = "Молниеносный менингококковый менингит (воспаление оболочек мозга) и менингококцемия (сепсис), вызванные менингококком серогрупп A, C, W, Y.",
            vaccines = "МенКвадфи (Франция / США, с 6 нед), Нименрикс (Бельгия, с 6 нед), Менактра (США, с 9 мес)"
        ),
        InfectionRow(
            id = "menb", section = "extra", name = "Менингококк группы B", sub = "Бексеро / Труменба",
            protects = "Менингококковый менингит и менингококцемия (сепсис), вызванные менингококком серогруппы B (наиболее частая у детей до 5 лет; в группе риска также подростки и люди с ослабленным иммунитетом).",
            vaccines = "Бексеро (Италия / Бельгия, с 2 мес), Труменба (США, с 10 лет)"
        ),
        InfectionRow(
            id = "varicella", section = "extra", name = "Ветряная оспа", sub = "Варилрикс / Варицелла",
            protects = "Ветряная оспа и её осложнения: неврологические (менингит, энцефалит, мозжечковая атаксия), ветряночная пневмония, вторичные бактериальные инфекции кожи, а в будущем — снижение риска опоясывающего герпеса.",
            vaccines = "Варилрикс (Бельгия, планово с 12 мес; по показаниям с 9 мес), Варицелла (Китай, с 12 мес)"
        ),
        InfectionRow(
            id = "hepa", section = "extra", name = "Гепатит A", sub = "В г. Минске — бесплатно (рег. календарь) / по РБ — платно",
            protects = "Острое вирусное поражение печени, вызванное вирусом гепатита A, и связанные с ним тяжёлые гастроэнтериты (тошнота, рвота, интоксикация, желтуха). В г. Минске вакцинация детей входит в региональный календарь и проводится бесплатно.",
            vaccines = "Хаврикс 720 (Бельгия, с 12 мес до 15 лет; Хаврикс 1440 с 16 лет), Хеалив (Китай, детская с 1 года до 16 лет), Аваксим 80 (Франция, с 12 мес до 15 лет)"
        ),
        InfectionRow(
            id = "tbe", section = "extra", name = "Клещевой энцефалит", sub = "ТикоВак / Клещ-Э-Вак / ЭнцеВир Нео",
            protects = "Вирусный клещевой энцефалит — тяжёлое поражение центральной нервной системы (головного и спинного мозга), передающееся через укус инфицированного клеща (встретить клеща можно не только в лесу, но и в городском парке, сквере или во дворе у дома).",
            vaccines = "ТикоВак Джуниор (Австрия, с 1 года до 15 лет; ТикоВак с 16 лет), Клещ-Э-Вак (Россия, с 1 года до 16 лет; взрослая с 16 лет), ЭнцеВир Нео детский (Россия, с 3 до 17 лет)"
        )
    )

    fun getStandardCells(): Map<String, VaccineCell> = linkedMapOf(
        "bcg|0d" to VaccineCell("V1", "free", "БЦЖ-М (Россия)", "", "separate", "planned", "", "На 3–5 сутки в роддоме"),
        "hepb|0d" to VaccineCell("V1", "free", "Эувакс B (Ю. Корея)", "", "separate", "planned", "", "В первые 12 часов жизни"),
        "hepb|2m" to VaccineCell("V2", "both", "Эупента (Ю. Корея)", "Гексаксим (Франция) / Инфанрикс Гекса", "together", "planned", "", "В составе комплексной вакцины"),
        "hepb|3m" to VaccineCell("V3", "both", "Эупента (Ю. Корея)", "Гексаксим (Франция)", "together", "planned", "", "В составе комплексной вакцины"),
        "hepb|4m" to VaccineCell("V4", "both", "Эупента (Ю. Корея)", "Гексаксим (Франция) / Инфанрикс Гекса", "together", "planned", "", "В составе комплексной вакцины"),

        "pneumo|2m" to VaccineCell("V1", "free", "Превенар 13 / Синфлорикс", "", "together", "planned", "", "Бесплатно с 2025 г."),
        "pneumo|4m" to VaccineCell("V2", "free", "Превенар 13 / Синфлорикс", "", "together", "planned", "", ""),
        "pneumo|12m" to VaccineCell("RV", "free", "Превенар 13 / Синфлорикс", "", "together", "planned", "", "Закрепляющая 3-я доза"),

        "dtap|2m" to VaccineCell("V1", "both", "Эупента (Ю. Корея)", "Гексаксим / Пентаксим (Франция)", "together"),
        "dtap|3m" to VaccineCell("V2", "both", "Эупента (Ю. Корея)", "Гексаксим / Пентаксим (Франция)", "together"),
        "dtap|4m" to VaccineCell("V3", "both", "Эупента (Ю. Корея)", "Гексаксим / Пентаксим (Франция)", "together"),
        "dtap|18m" to VaccineCell("RV1", "both", "АКДС (Россия)", "Пентаксим / Тетраксим (Франция)", "together"),
        "dtap|6y" to VaccineCell("RV2", "both", "Бустер с коклюшем (по календарю РБ)", "Адасель (Канада) / Бустрикс (Бельгия)", "together", "planned", "", "С 2025 г. с коклюшным компонентом"),
        "dtap|11y" to VaccineCell("RV3", "free", "АД-м (Россия)", "", "together", "planned", "", "Дифтерия"),
        "dtap|16y" to VaccineCell("RV4", "free", "АДС-м (Россия)", "", "separate", "planned", "", "Дифтерия + столбняк"),

        "hib|2m" to VaccineCell("V1", "both", "В составе Эупента", "В составе Гексаксим / Пентаксим", "together"),
        "hib|3m" to VaccineCell("V2", "both", "В составе Эупента", "В составе Гексаксим / Пентаксим", "together"),
        "hib|4m" to VaccineCell("V3", "both", "В составе Эупента", "В составе Гексаксим / Пентаксим", "together"),

        "polio|2m" to VaccineCell("V1", "both", "ИПВ", "В составе Гексаксим / Пентаксим", "together"),
        "polio|3m" to VaccineCell("V2", "both", "ИПВ", "В составе Гексаксим / Пентаксим", "together"),
        "polio|4m" to VaccineCell("V3", "both", "ИПВ", "В составе Гексаксим / Пентаксим", "together"),
        "polio|7y" to VaccineCell("RV", "free", "Имовакс Полио / Полимилекс", "", "separate"),

        "mmr|12m" to VaccineCell("V1", "both", "Вактривир / Приорикс", "Приорикс (Бельгия)", "together"),
        "mmr|6y" to VaccineCell("RV", "both", "Вактривир / Приорикс", "Приорикс (Бельгия)", "together"),

        "hpv|11y" to VaccineCell("V1+V2", "both", "Цеколин (Китай)", "Гардасил 4 / Гардасил 9 (США)", "together", "planned", "", "2 дозы с интервалом 6 мес"),
        "flu|6m" to VaccineCell("V1+V2", "both", "Гриппол Плюс (Россия)", "Ваксигрип Тетра / Инфлювак Тетра", "together", "planned", "", "При первой вакцинации до 9 лет — 2 дозы"),
        "flu|season" to VaccineCell("Ежег.", "both", "Гриппол Плюс (Россия)", "Ваксигрип Тетра (Франция) / Инфлювак", "together", "planned", "", "Ежегодно осенью"),

        "rota|2m" to VaccineCell("V1", "paid", "", "РотаТек (США) / Рота-V-Эйд (Индия)", "together", "planned", "", "Капли в рот, старт строго до 12 нед"),
        "rota|3m" to VaccineCell("V2", "paid", "", "РотаТек / Рота-V-Эйд", "together"),
        "rota|4m" to VaccineCell("V3", "paid", "", "РотаТек / Рота-V-Эйд", "together", "planned", "", "Завершить до 32 нед жизни"),

        "menacwy|9m" to VaccineCell("V1", "paid", "", "Менактра (США)", "separate"),
        "menacwy|12m" to VaccineCell("V2", "paid", "", "Менактра (США)", "separate", "planned", "", "Через ≥3 мес после V1"),

        "menb|3m" to VaccineCell("V1", "paid", "", "Бексеро (Италия/Бельгия)", "separate"),
        "menb|6m" to VaccineCell("V2", "paid", "", "Бексеро", "separate"),
        "menb|15m" to VaccineCell("RV", "paid", "", "Бексеро", "together"),

        "varicella|12m" to VaccineCell("V1", "paid", "", "Варилрикс (Бельгия)", "together", "planned", "", "Можно в 1 день с КПК"),
        "varicella|18m" to VaccineCell("V2", "paid", "", "Варилрикс (Бельгия)", "together"),

        "hepa|12m" to VaccineCell("V1", "both", "Хеалив / Хаврикс 720 (бесплатно в г. Минске)", "Хаврикс 720 (Бельгия) / Хеалив (Китай)", "separate", "planned", "", "В г. Минске — бесплатно по рег. календарю; в др. регионах РБ — платно"),
        "hepa|18m" to VaccineCell("V2", "both", "Хеалив / Хаврикс 720 (бесплатно в г. Минске)", "Хаврикс 720 (Бельгия) / Хеалив (Китай)", "separate", "planned", "", "Через 6–12 мес после V1"),

        "tbe|15m" to VaccineCell("V1+V2", "paid", "", "ТикоВак Джуниор (Австрия) / Клещ-Э-Вак", "together", "planned", "", "Старт зимой–весной"),
        "tbe|season" to VaccineCell("V3/RV", "paid", "", "ТикоВак Джуниор / Клещ-Э-Вак", "separate", "planned", "", "V3 через 5–12 мес, далее раз в 3 года")
    )

    fun getCatchupCells(): Map<String, VaccineCell> = linkedMapOf(
        "dtap|v1" to VaccineCell("V1", "both", "АКДС + ИПВ", "Пентаксим / Гексаксим (Франция)", "together", "planned", "", "Старт догоняющего графика"),
        "hepb|v1" to VaccineCell("V1", "both", "Эувакс B (Ю. Корея)", "В составе Гексаксим", "together"),
        "pneumo|v1" to VaccineCell("V1", "free", "Превенар 13 (1 доза старше 2 лет)", "", "together"),
        "mmr|v1" to VaccineCell("V1", "both", "Вактривир", "Приорикс (Бельгия)", "together"),
        "dtap|v2" to VaccineCell("V2", "both", "АКДС + ИПВ", "Пентаксим (Франция)", "together", "planned", "", "Через 1 мес после V1"),
        "hepb|v2" to VaccineCell("V2", "free", "Эувакс B", "", "together", "planned", "", "Через 1 мес после V1"),
        "varicella|v2" to VaccineCell("V1", "paid", "", "Варилрикс (Бельгия)", "together", "planned", "", "Не ранее 4 нед после КПК"),
        "dtap|v3" to VaccineCell("V3", "both", "АКДС + ИПВ", "Пентаксим (Франция)", "together", "planned", "", "Через 1 мес после V2"),
        "menacwy|v3" to VaccineCell("V1", "paid", "", "Менактра (США)", "together", "planned", "", "Старше 2 лет — 1 доза"),
        "varicella|v4" to VaccineCell("V2", "paid", "", "Варилрикс (Бельгия)", "together", "planned", "", "Через ≥6 нед после V1"),
        "hepa|v4" to VaccineCell("V1", "paid", "", "Хаврикс 720 (Бельгия)", "together"),
        "hepb|v5" to VaccineCell("V3", "free", "Эувакс B", "", "together", "planned", "", "Через 6 мес от V1"),
        "dtap|v6" to VaccineCell("RV1", "both", "АКДС", "Пентаксим / Тетраксим (Франция)", "together", "planned", "", "Через 6–12 мес после V3"),
        "hepa|v6" to VaccineCell("V2", "paid", "", "Хаврикс 720 (Бельгия)", "together"),
        "mmr|v7" to VaccineCell("RV", "free", "Приорикс / Вактривир", "", "together", "planned", "", "В 6 лет перед школой")
    )

    fun drugSuggestionsFor(infId: String): Pair<List<String>, List<String>> = when (infId) {
        "bcg" -> listOf("БЦЖ-М (Россия)", "БЦЖ (Россия / Болгария)") to emptyList<String>()
        "hepb" -> listOf("Эувакс B (Ю. Корея)", "Эупента (Ю. Корея)", "Регевак B (Россия)") to listOf("Гексаксим (Франция)", "Инфанрикс Гекса (Бельгия)", "Энджерикс B (Бельгия)")
        "pneumo" -> listOf("Превенар 13 (Ирландия)", "Синфлорикс (Бельгия)") to listOf("Превенар 20 (США)", "Превенар 13 (Ирландия)")
        "dtap" -> listOf("Эупента (Ю. Корея)", "АКДС (Россия)", "Бустер с коклюшем (РБ)", "АД-м / АДС-м (Россия)") to listOf("Гексаксим (Франция)", "Пентаксим (Франция)", "Инфанрикс Гекса (Бельгия)", "Тетраксим (Франция)", "Адасель (Канада)", "Бустрикс (Бельгия)")
        "hib" -> listOf("В составе Эупента", "Акт-ХИБ (Франция)") to listOf("В составе Гексаксим / Пентаксим", "Хиберикс (Бельгия)")
        "polio" -> listOf("ИПВ", "Имовакс Полио (Франция)", "Полимилекс") to listOf("В составе Гексаксим / Пентаксим", "Имовакс Полио (Франция)")
        "mmr" -> listOf("Вактривир (Россия)", "Приорикс (Бельгия)") to listOf("Приорикс (Бельгия)", "M-M-R II (США)")
        "hpv" -> listOf("Цеколин (Китай)") to listOf("Гардасил 9 (США)", "Гардасил 4 (США)", "Церварикс (Бельгия)")
        "flu" -> listOf("Гриппол Плюс (Россия)", "Ультрикс Квадри (Россия)") to listOf("Ваксигрип Тетра (Франция)", "Инфлювак Тетра (Нидерланды)")
        "rota" -> emptyList<String>() to listOf("РотаТек (США)", "Рота-V-Эйд (Индия)")
        "menacwy" -> emptyList<String>() to listOf("МенКвадфи (Франция)", "Менактра (США)", "Нименрикс (Бельгия)")
        "menb" -> emptyList<String>() to listOf("Бексеро (Италия / Бельгия)", "Труменба (США)")
        "varicella" -> emptyList<String>() to listOf("Варилрикс (Бельгия)", "Варицелла (Китай)")
        "hepa" -> listOf("Хеалив (беспл. в г. Минске)", "Хаврикс 720 (беспл. в г. Минске)") to listOf("Хаврикс 720 (Бельгия)", "Аваксим 80 (Франция)", "Хеалив (Китай)")
        "tbe" -> emptyList<String>() to listOf("ТикоВак Джуниор (Австрия)", "Клещ-Э-Вак (Россия)", "ЭнцеВир Нео (Россия)")
        else -> listOf("По Нац. календарю РБ") to listOf("Импортная вакцина")
    }

    val quickNotes: List<String> = listOf(
        "Можно в 1 день с другими прививками",
        "Интервал ≥4 нед от предыдущей дозы",
        "Капли в рот",
        "Проводится отдельным визитом",
        "В составе комплексной вакцины",
        "Через 6–12 мес после V1"
    )

    fun buildPlanFromWizard(
        config: WizardConfig,
        doneCounts: Map<String, Int>,
        doctor: DoctorProfile
    ): CalendarPlan {
        val isCatchup = config.scheduleMode == "catchup"
        val cols = if (isCatchup) getCatchupCols() else getStandardCols()
        val infections = getDefaultInfections()
        val rawCells = (if (isCatchup) getCatchupCells() else getStandardCells()).toMutableMap()

        // Filter extra vaccines based on toggles
        val disabledExtras = buildSet {
            if (!config.includeRota) add("rota")
            if (!config.includeMenACWY) add("menacwy")
            if (!config.includeMenB) add("menb")
            if (!config.includeVaricella) add("varicella")
            if (!config.includeHepA) add("hepa")
            if (!config.includeTbe) add("tbe")
        }
        rawCells.keys.removeAll { key -> key.substringBefore("|") in disabledExtras }

        // Apply regional & sex & default payment rules
        val updatedCells = linkedMapOf<String, VaccineCell>()
        for ((key, cell) in rawCells) {
            val infId = key.substringBefore("|")
            var c = cell

            // Sex rule for HPV
            if (infId == "hpv") {
                c = if (config.childSex == "male") {
                    c.copy(payment = "paid", freeDrug = "", paidDrug = c.paidDrug.ifBlank { "Гардасил 4 / Гардасил 9 (США)" })
                } else {
                    c.copy(payment = "both", freeDrug = "Цеколин (Китай)", paidDrug = c.paidDrug.ifBlank { "Гардасил 4 / Гардасил 9 (США)" })
                }
            }

            // City rule for HepA
            if (infId == "hepa") {
                c = if (config.childCity == "minsk") {
                    c.copy(
                        payment = "free",
                        freeDrug = "Хеалив / Хаврикс 720 (бесплатно в г. Минске)",
                        paidDrug = "",
                        note = "В г. Минске — бесплатно по региональному календарю"
                    )
                } else {
                    c.copy(
                        payment = "paid",
                        freeDrug = "",
                        paidDrug = "Хаврикс 720 (Бельгия) / Хеалив (Китай)",
                        note = "Сверх календаря (в регионах РБ — платно)"
                    )
                }
            }

            // Apply global payment preference for flexible ("both") cells
            if (c.payment == "both" && config.defaultPayment != "both") {
                c = if (config.defaultPayment == "free") {
                    c.copy(payment = "free", paidDrug = "")
                } else {
                    c.copy(payment = "paid", freeDrug = "")
                }
            }

            updatedCells[key] = c
        }

        // Apply history done counts: mark first N doses of each infection as "done"
        val colOrder = cols.mapIndexed { idx, col -> col.key to idx }.toMap()
        doneCounts.forEach { (infId, count) ->
            if (count > 0) {
                val infKeys = updatedCells.keys
                    .filter { it.startsWith("$infId|") }
                    .sortedBy { colOrder[it.substringAfter("|")] ?: 999 }
                infKeys.take(count).forEach { k ->
                    updatedCells[k]?.let { existing ->
                        updatedCells[k] = existing.copy(status = "done")
                    }
                }
            }
        }

        val defaultNote = config.doctorNote.ifBlank {
            if (isCatchup) "Индивидуальный догоняющий график вакцинации."
            else "Индивидуальный план на базе Нац. календаря РБ + доп. защита."
        }

        return CalendarPlan(
            planId = "plan_${System.currentTimeMillis()}",
            childName = config.childName.ifBlank { "Новый ребёнок" },
            childDob = config.childDob,
            childSex = config.childSex,
            childCity = config.childCity,
            doctorNote = defaultNote,
            doctorSig = doctor.signature,
            doctorIg = doctor.ig,
            doctorTg = doctor.tg,
            cols = cols,
            infections = infections,
            cells = updatedCells
        )
    }

    fun applyComboToVisit(plan: CalendarPlan, colKey: String, combo: ComboPreset): CalendarPlan {
        val mutable = plan.cells.toMutableMap()
        val colIdxMap = plan.cols.mapIndexed { idx, c -> c.key to idx }.toMap()
        val targetIdx = colIdxMap[colKey] ?: 0

        for (infId in combo.infectionIds) {
            val cellKey = "$infId|$colKey"
            val existing = mutable[cellKey]
            val code = existing?.code ?: run {
                val priorCount = mutable.keys.count { k ->
                    k.startsWith("$infId|") && (colIdxMap[k.substringAfter("|")] ?: 999) < targetIdx
                }
                when (priorCount) {
                    0 -> "V1"
                    1 -> "V2"
                    2 -> "V3"
                    3 -> if (infId == "hepb") "V4" else "RV1"
                    else -> "RV"
                }
            }
            mutable[cellKey] = VaccineCell(
                code = code,
                payment = combo.payment,
                freeDrug = combo.freeDrug,
                paidDrug = combo.paidDrug,
                compat = "together",
                status = existing?.status ?: "planned",
                doneDate = existing?.doneDate ?: "",
                note = existing?.note?.ifBlank { "В составе комплексной вакцины" } ?: "В составе комплексной вакцины",
                parentNote = existing?.parentNote ?: ""
            )
        }
        return plan.copy(cells = mutable, updatedAt = System.currentTimeMillis())
    }

    fun moveCell(
        plan: CalendarPlan,
        infId: String,
        oldColKey: String,
        newColKey: String,
        updatedCell: VaccineCell,
        cascadeShift: Boolean
    ): CalendarPlan {
        val mutable = plan.cells.toMutableMap()
        if (oldColKey == newColKey) {
            mutable["$infId|$newColKey"] = updatedCell
            return plan.copy(cells = mutable, updatedAt = System.currentTimeMillis())
        }

        val colKeys = plan.cols.map { it.key }
        val oldIdx = colKeys.indexOf(oldColKey)
        val newIdx = colKeys.indexOf(newColKey)
        val delta = if (oldIdx >= 0 && newIdx >= 0) newIdx - oldIdx else 0

        mutable.remove("$infId|$oldColKey")
        mutable["$infId|$newColKey"] = updatedCell

        if (cascadeShift && delta != 0 && oldIdx >= 0) {
            // Find subsequent doses of the same infection after oldIdx
            val subsequent = plan.cells.entries
                .filter { (k, _) ->
                    k.startsWith("$infId|") && colKeys.indexOf(k.substringAfter("|")) > oldIdx
                }
                .sortedBy { (k, _) -> colKeys.indexOf(k.substringAfter("|")) }

            // Remove old positions first
            subsequent.forEach { (k, _) -> mutable.remove(k) }
            // Reinsert shifted
            subsequent.forEach { (k, cell) ->
                val curIdx = colKeys.indexOf(k.substringAfter("|"))
                val targetIdx = (curIdx + delta).coerceIn(0, colKeys.lastIndex)
                val targetColKey = colKeys[targetIdx]
                if (!mutable.containsKey("$infId|$targetColKey")) {
                    mutable["$infId|$targetColKey"] = cell
                }
            }
        }
        return plan.copy(cells = mutable, updatedAt = System.currentTimeMillis())
    }
}
