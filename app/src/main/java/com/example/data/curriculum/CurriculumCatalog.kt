package com.example.data.curriculum

import com.example.domain.model.BadgeItem
import com.example.domain.model.GardenChapter
import com.example.domain.model.LetterForms
import com.example.domain.model.PersianLetter
import com.example.domain.model.SentenceLesson
import com.example.domain.model.WordLesson
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SunnyMarigold

object CurriculumCatalog {

    val chapters: List<GardenChapter> = listOf(
        GardenChapter(
            index = 1,
            title = "باغ اول: آفتاب و باران",
            subtitle = "۸ نشانه اول کلاس اول (رایگان)",
            emoji = "☀️",
            accentColor = SunnyMarigold
        ),
        GardenChapter(
            index = 2,
            title = "باغ دوم: پروانه و گل",
            subtitle = "نشانه‌های بهاری و شاد",
            emoji = "🦋",
            accentColor = SoftMint
        ),
        GardenChapter(
            index = 3,
            title = "باغ سوم: جنگل خورشید",
            subtitle = "نشانه‌های ماجراجو",
            emoji = "🌳",
            accentColor = CoralPeach
        ),
        GardenChapter(
            index = 4,
            title = "باغ چهارم: صدف و عسل",
            subtitle = "نشانه‌های قهرمان",
            emoji = "🍯",
            accentColor = LavenderBerry
        )
    )

    // 32 Persian letters ordered according to Iranian 1st-grade textbook pedagogy
    val letters: List<PersianLetter> = listOf(
        PersianLetter(
            id = "alef", orderIndex = 1, chapterIndex = 1,
            glyph = "ا", displayGlyph = "آ / ا", name = "اَلِف (آ / ا)",
            phoneticCue = "صدای آ کشیده مثل آب و اَ مثل اَنار",
            forms = LetterForms("آ / ا", "آ / ا", "ـا", "ـا"),
            characterTitle = "آقا ابرِ مهربان", characterEmoji = "☁️",
            exampleWord = "آب", exampleEmoji = "💧",
            exampleSentence = "آب برای گل‌ها خیلی خوب است.",
            tracingHint = "از بالا صاف به سمت پایین بکش، بعد کلاه قشنگش رو بذار!",
            accentColor = SkyBlue, isFreeStarter = true
        ),
        PersianLetter(
            id = "be", orderIndex = 2, chapterIndex = 1,
            glyph = "ب", displayGlyph = "ب", name = "بِ",
            phoneticCue = "صدای بِ مثل بابا و بادام",
            forms = LetterForms("ب", "بـ", "ـبـ", "ـب"),
            characterTitle = "بابای قایق‌سوار", characterEmoji = "⛵",
            exampleWord = "بابا", exampleEmoji = "👨",
            exampleSentence = "بابا با قایق روی آب رفت.",
            tracingHint = "مثل یک قایق بخند و یک نقطه زیرش بذار!",
            accentColor = SoftMint, isFreeStarter = true
        ),
        PersianLetter(
            id = "mim", orderIndex = 3, chapterIndex = 1,
            glyph = "م", displayGlyph = "م", name = "میم",
            phoneticCue = "صدای مِ مثل مادر و مداد",
            forms = LetterForms("م", "مـ", "ـمـ", "ـم"),
            characterTitle = "مادر مهربان", characterEmoji = "🌷",
            exampleWord = "مادر", exampleEmoji = "👩",
            exampleSentence = "مادر گل سرخ را دوست دارد.",
            tracingHint = "یک دایره کوچک بکش و دسته‌اش رو بیار پایین!",
            accentColor = CoralPeach, isFreeStarter = true
        ),
        PersianLetter(
            id = "dal", orderIndex = 4, chapterIndex = 1,
            glyph = "د", displayGlyph = "د", name = "دال",
            phoneticCue = "صدای دِ مثل درخت و دوست",
            forms = LetterForms("د", "د", "ـد", "ـد"),
            characterTitle = "دارکوب دانا", characterEmoji = "🐦",
            exampleWord = "درخت", exampleEmoji = "🌳",
            exampleSentence = "درخت سبز پر از برگ است.",
            tracingHint = "از بالا کج بیا جلو و روی خط بشین!",
            accentColor = LeafGreen, isFreeStarter = true
        ),
        PersianLetter(
            id = "sin", orderIndex = 5, chapterIndex = 1,
            glyph = "س", displayGlyph = "س", name = "سین",
            phoneticCue = "صدای سِ مثل سیب و سبد",
            forms = LetterForms("س", "سـ", "ـسـ", "ـس"),
            characterTitle = "سنجاب سرحال", characterEmoji = "🐿️",
            exampleWord = "سیب", exampleEmoji = "🍎",
            exampleSentence = "سیب قرمز توی سبد است.",
            tracingHint = "سه تا دندانه کوچک و یک کاسه گرد قشنگ!",
            accentColor = CoralPeach, isFreeStarter = true
        ),
        PersianLetter(
            id = "te", orderIndex = 6, chapterIndex = 1,
            glyph = "ت", displayGlyph = "ت", name = "تِ",
            phoneticCue = "صدای تِ مثل توت و توپ",
            forms = LetterForms("ت", "تـ", "ـتـ", "ـت"),
            characterTitle = "توت‌فرنگی خندان", characterEmoji = "🍓",
            exampleWord = "توت", exampleEmoji = "🫐",
            exampleSentence = "توت شیرین روی شاخه است.",
            tracingHint = "شبیه قایق ب است ولی دو تا چشم بالای سرش داره!",
            accentColor = SunnyMarigold, isFreeStarter = true
        ),
        PersianLetter(
            id = "re", orderIndex = 7, chapterIndex = 1,
            glyph = "ر", displayGlyph = "ر", name = "رِ",
            phoneticCue = "صدای رِ مثل رنگین‌کمان و روباه",
            forms = LetterForms("ر", "ر", "ـر", "ـر"),
            characterTitle = "روباه بازیگوش", characterEmoji = "🦊",
            exampleWord = "رنگین‌کمان", exampleEmoji = "🌈",
            exampleSentence = "رنگین‌کمان هفت رنگ زیبا دارد.",
            tracingHint = "مثل سرسره از بالا سُر بخور پایین!",
            accentColor = LavenderBerry, isFreeStarter = true
        ),
        PersianLetter(
            id = "nun", orderIndex = 8, chapterIndex = 1,
            glyph = "ن", displayGlyph = "ن", name = "نون",
            phoneticCue = "صدای نِ مثل نان و نردبان",
            forms = LetterForms("ن", "نـ", "ـنـ", "ـن"),
            characterTitle = "نانوای مهربان", characterEmoji = "🥖",
            exampleWord = "نان", exampleEmoji = "🍞",
            exampleSentence = "نان تازه بوی خوبی دارد.",
            tracingHint = "یک کاسه گرد عمیق با یک ستاره وسطش!",
            accentColor = SunnyMarigold, isFreeStarter = true
        ),

        // Chapter 2: Butterfly & Flower
        PersianLetter(
            id = "ze", orderIndex = 9, chapterIndex = 2,
            glyph = "ز", displayGlyph = "ز", name = "زِ",
            phoneticCue = "صدای زِ مثل زنبور و زرافه",
            forms = LetterForms("ز", "ز", "ـز", "ـز"),
            characterTitle = "زنبور زرنگ", characterEmoji = "🐝",
            exampleWord = "زرافه", exampleEmoji = "🦒",
            exampleSentence = "زرافه گردن بلندی دارد.",
            tracingHint = "شبیه سرسره ر با یک نقطه بالای سرش!",
            accentColor = SunnyMarigold
        ),
        PersianLetter(
            id = "pe", orderIndex = 10, chapterIndex = 2,
            glyph = "پ", displayGlyph = "پ", name = "پِ",
            phoneticCue = "صدای پِ مثل پروانه و پرتقال",
            forms = LetterForms("پ", "پـ", "ـپـ", "ـپ"),
            characterTitle = "پروانه رنگارنگ", characterEmoji = "🦋",
            exampleWord = "پروانه", exampleEmoji = "🦋",
            exampleSentence = "پروانه روی گل سفید نشست.",
            tracingHint = "قایق مهربان با سه تا نقطه زیرش!",
            accentColor = LavenderBerry
        ),
        PersianLetter(
            id = "gaf", orderIndex = 11, chapterIndex = 2,
            glyph = "گ", displayGlyph = "گ", name = "گاف",
            phoneticCue = "صدای گِ مثل گل و گنجشک",
            forms = LetterForms("گ", "گـ", "ـگـ", "ـگ"),
            characterTitle = "گربه گل‌پسر", characterEmoji = "🐱",
            exampleWord = "گُل", exampleEmoji = "🌸",
            exampleSentence = "گل‌های باغ خیلی خوشبو هستند.",
            tracingHint = "شبیه ک است با دو تا سرکش موازی!",
            accentColor = LeafGreen
        ),
        PersianLetter(
            id = "fe", orderIndex = 12, chapterIndex = 2,
            glyph = "ف", displayGlyph = "ف", name = "فِ",
            phoneticCue = "صدای فِ مثل فیل و فانوس",
            forms = LetterForms("ف", "فـ", "ـفـ", "ـف"),
            characterTitle = "فیل مهربان", characterEmoji = "🐘",
            exampleWord = "فیل", exampleEmoji = "🐘",
            exampleSentence = "فیل با خرطومش آب می‌پاشد.",
            tracingHint = "یک سر گرد روی خط با بدنه قایقی و یک نقطه!",
            accentColor = SkyBlue
        ),
        PersianLetter(
            id = "kaf", orderIndex = 13, chapterIndex = 2,
            glyph = "ک", displayGlyph = "ک", name = "کاف",
            phoneticCue = "صدای کِ مثل کتاب و کبوتر",
            forms = LetterForms("ک", "کـ", "ـکـ", "ـک"),
            characterTitle = "کبوتر کتاب‌خوان", characterEmoji = "🕊️",
            exampleWord = "کتاب", exampleEmoji = "📖",
            exampleSentence = "من کتاب داستان را می‌خوانم.",
            tracingHint = "از بالا بیا پایین، کفش رو بکش و کلاهش رو بذار!",
            accentColor = SoftMint
        ),
        PersianLetter(
            id = "vav", orderIndex = 14, chapterIndex = 2,
            glyph = "و", displayGlyph = "و", name = "واو",
            phoneticCue = "صدای او / وِ مثل ورزش و وان",
            forms = LetterForms("و", "و", "ـو", "ـو"),
            characterTitle = "ورزشکار شاد", characterEmoji = "⚽",
            exampleWord = "ورزش", exampleEmoji = "🏃",
            exampleSentence = "ورزش ما را سالم و شاد می‌کند.",
            tracingHint = "یک حلقه گرد و یک دم سرسره‌ای به پایین!",
            accentColor = CoralPeach
        ),
        PersianLetter(
            id = "shin", orderIndex = 15, chapterIndex = 2,
            glyph = "ش", displayGlyph = "ش", name = "شین",
            phoneticCue = "صدای شِ مثل شیر و شمع",
            forms = LetterForms("ش", "شـ", "ـشـ", "ـش"),
            characterTitle = "شیر شجاع", characterEmoji = "🦁",
            exampleWord = "شیر", exampleEmoji = "🦁",
            exampleSentence = "شیر جنگل تاج طلایی دارد.",
            tracingHint = "شبیه س با سه تا ستاره درخشان بالاش!",
            accentColor = SunnyMarigold
        ),
        PersianLetter(
            id = "ye", orderIndex = 16, chapterIndex = 2,
            glyph = "ی", displayGlyph = "ی", name = "یِ",
            phoneticCue = "صدای ای / یِ مثل یاس و یخ",
            forms = LetterForms("ی", "یـ", "ـیـ", "ـی"),
            characterTitle = "یاس خوشبو", characterEmoji = "🌼",
            exampleWord = "یاس", exampleEmoji = "💮",
            exampleSentence = "گل یاس توی حیاط شکفته است.",
            tracingHint = "مثل اردک کوچولو روی آب شنا کن!",
            accentColor = SoftMint
        ),

        // Chapter 3: Sun & Forest
        PersianLetter(
            id = "khe", orderIndex = 17, chapterIndex = 3,
            glyph = "خ", displayGlyph = "خ", name = "خِ",
            phoneticCue = "صدای خِ مثل خورشید و خرگوش",
            forms = LetterForms("خ", "خـ", "ـخـ", "ـخ"),
            characterTitle = "خرگوش خندان", characterEmoji = "🐰",
            exampleWord = "خورشید", exampleEmoji = "🌞",
            exampleSentence = "خورشید به باغ ما می‌تابد.",
            tracingHint = "شکم گرد قشنگ و یک نقطه روی سرش!",
            accentColor = SunnyMarigold
        ),
        PersianLetter(
            id = "ghaf", orderIndex = 18, chapterIndex = 3,
            glyph = "ق", displayGlyph = "ق", name = "قاف",
            phoneticCue = "صدای قِ مثل قو و قاشق",
            forms = LetterForms("ق", "قـ", "ـقـ", "ـق"),
            characterTitle = "قوی سفید", characterEmoji = "🦢",
            exampleWord = "قو", exampleEmoji = "🦢",
            exampleSentence = "قوی سفید روی برکه شنا می‌کند.",
            tracingHint = "یک دایره، یک کاسه گرد عمیق و دو نقطه بالا!",
            accentColor = SkyBlue
        ),
        PersianLetter(
            id = "lam", orderIndex = 19, chapterIndex = 3,
            glyph = "ل", displayGlyph = "ل", name = "لام",
            phoneticCue = "صدای لِ مثل لک‌لک و لیوان",
            forms = LetterForms("ل", "لـ", "ـلـ", "ـل"),
            characterTitle = "لک‌لک مهربان", characterEmoji = "🦩",
            exampleWord = "لیوان", exampleEmoji = "🥛",
            exampleSentence = "یک لیوان شیر تازه بخور.",
            tracingHint = "مثل عصای پدربزرگ از بالا بیا و گرد شو!",
            accentColor = CoralPeach
        ),
        PersianLetter(
            id = "jim", orderIndex = 20, chapterIndex = 3,
            glyph = "ج", displayGlyph = "ج", name = "جیم",
            phoneticCue = "صدای جِ مثل جوجه و جنگل",
            forms = LetterForms("ج", "جـ", "ـجـ", "ـج"),
            characterTitle = "جوجه طلایی", characterEmoji = "🐥",
            exampleWord = "جوجه", exampleEmoji = "🐤",
            exampleSentence = "جوجه طلایی جیک‌جیک می‌کند.",
            tracingHint = "ابروی کج و شکم گرد با یک نقطه توی شکمش!",
            accentColor = SunnyMarigold
        ),
        PersianLetter(
            id = "he_do_cheshm", orderIndex = 21, chapterIndex = 3,
            glyph = "ه", displayGlyph = "ه", name = "هِ دوچشم",
            phoneticCue = "صدای هِ مثل هندوانه و هواپیما",
            forms = LetterForms("ه", "هـ", "ـهـ", "ـه"),
            characterTitle = "هواپیمای آبی", characterEmoji = "✈️",
            exampleWord = "هندوانه", exampleEmoji = "🍉",
            exampleSentence = "هندوانه شیرین و خنک است.",
            tracingHint = "مثل پروانه یا عدد پنج گرد!",
            accentColor = LeafGreen
        ),
        PersianLetter(
            id = "che", orderIndex = 22, chapterIndex = 3,
            glyph = "چ", displayGlyph = "چ", name = "چِ",
            phoneticCue = "صدای چِ مثل چتر و چشم",
            forms = LetterForms("چ", "چـ", "ـچـ", "ـچ"),
            characterTitle = "چتر رنگارنگ", characterEmoji = "☂️",
            exampleWord = "چتر", exampleEmoji = "☔",
            exampleSentence = "در باران چتر قشنگم را باز می‌کنم.",
            tracingHint = "شبیه ج است ولی سه نقطه توی شکمش داره!",
            accentColor = LavenderBerry
        ),
        PersianLetter(
            id = "zhe", orderIndex = 23, chapterIndex = 3,
            glyph = "ژ", displayGlyph = "ژ", name = "ژِ",
            phoneticCue = "صدای ژِ مثل ژاله و ژله",
            forms = LetterForms("ژ", "ژ", "ـژ", "ـژ"),
            characterTitle = "ژله میوه‌ای", characterEmoji = "🍮",
            exampleWord = "ژله", exampleEmoji = "🍨",
            exampleSentence = "ژله توت‌فرنگی خیلی خوشمزه است.",
            tracingHint = "سرسره ر است با سه تا نقطه بالا!",
            accentColor = CoralPeach
        ),
        PersianLetter(
            id = "ta", orderIndex = 24, chapterIndex = 3,
            glyph = "ط", displayGlyph = "ط", name = "طا",
            phoneticCue = "صدای تِ در کلماتی مثل طوطی و طبل",
            forms = LetterForms("ط", "طـ", "ـطـ", "ـط"),
            characterTitle = "طوطی سخنگو", characterEmoji = "🦜",
            exampleWord = "طوطی", exampleEmoji = "🦜",
            exampleSentence = "طوطی سبز سلام می‌کند.",
            tracingHint = "بدنه خوابیده با یک دسته صاف از بالا!",
            accentColor = LeafGreen
        ),

        // Chapter 4: Pearl & Honey
        PersianLetter(
            id = "za", orderIndex = 25, chapterIndex = 4,
            glyph = "ظ", displayGlyph = "ظ", name = "ظا",
            phoneticCue = "صدای زِ در کلماتی مثل ظرف و ظهر",
            forms = LetterForms("ظ", "ظـ", "ـظـ", "ـظ"),
            characterTitle = "ظرف رنگارنگ", characterEmoji = "🥣",
            exampleWord = "ظرف", exampleEmoji = "🍽️",
            exampleSentence = "ظرف میوه روی میز است.",
            tracingHint = "شبیه ط با یک نقطه کناری!",
            accentColor = SkyBlue
        ),
        PersianLetter(
            id = "sad", orderIndex = 26, chapterIndex = 4,
            glyph = "ص", displayGlyph = "ص", name = "صاد",
            phoneticCue = "صدای سِ در کلماتی مثل صابون و صدف",
            forms = LetterForms("ص", "صـ", "ـصـ", "ـص"),
            characterTitle = "صدف مروارید", characterEmoji = "🐚",
            exampleWord = "صدف", exampleEmoji = "🐚",
            exampleSentence = "صدف زیبا کنار دریا پیدا شد.",
            tracingHint = "بدنه ماهی با یک کاسه گرد و دندانه!",
            accentColor = SoftMint
        ),
        PersianLetter(
            id = "zad", orderIndex = 27, chapterIndex = 4,
            glyph = "ض", displayGlyph = "ض", name = "ضاد",
            phoneticCue = "صدای زِ در کلماتی مثل حوض و ریاضی",
            forms = LetterForms("ض", "ضـ", "ـضـ", "ـض"),
            characterTitle = "حوض ماهی", characterEmoji = "⛲",
            exampleWord = "حوض", exampleEmoji = "🐟",
            exampleSentence = "توی حوض آبی ماهی قرمز شنا می‌کند.",
            tracingHint = "شبیه ص است با یک نقطه بالای سرش!",
            accentColor = SkyBlue
        ),
        PersianLetter(
            id = "eyn", orderIndex = 28, chapterIndex = 4,
            glyph = "ع", displayGlyph = "ع", name = "عین",
            phoneticCue = "صدای اِ در کلماتی مثل عینک و عسل",
            forms = LetterForms("ع", "عـ", "ـعـ", "ـع"),
            characterTitle = "عسل شیرین", characterEmoji = "🍯",
            exampleWord = "عسل", exampleEmoji = "🍯",
            exampleSentence = "زنبورها عسل شیرین می‌سازند.",
            tracingHint = "یک نیم‌دایره کوچک بالا و یک شکم بزرگ پایین!",
            accentColor = SunnyMarigold
        ),
        PersianLetter(
            id = "gheyn", orderIndex = 29, chapterIndex = 4,
            glyph = "غ", displayGlyph = "غ", name = "غین",
            phoneticCue = "صدای قِ نرم مثل غنچه و قورباغه",
            forms = LetterForms("غ", "غـ", "ـغـ", "ـغ"),
            characterTitle = "غنچه گل", characterEmoji = "🌺",
            exampleWord = "غنچه", exampleEmoji = "🌹",
            exampleSentence = "غنچه گل در بهار باز می‌شود.",
            tracingHint = "شبیه ع است با یک نقطه بالاش!",
            accentColor = CoralPeach
        ),
        PersianLetter(
            id = "he_jimi", orderIndex = 30, chapterIndex = 4,
            glyph = "ح", displayGlyph = "ح", name = "حِ جیمی",
            phoneticCue = "صدای هِ در کلماتی مثل حلزون و حیاط",
            forms = LetterForms("ح", "حـ", "ـحـ", "ـح"),
            characterTitle = "حلزون آرام", characterEmoji = "🐌",
            exampleWord = "حلزون", exampleEmoji = "🐌",
            exampleSentence = "حلزون کوچک توی حیاط راه می‌رود.",
            tracingHint = "مثل ج و خ ولی بدون هیچ نقطه!",
            accentColor = LeafGreen
        ),
        PersianLetter(
            id = "se", orderIndex = 31, chapterIndex = 4,
            glyph = "ث", displayGlyph = "ث", name = "ثِ سه‌نقطه",
            phoneticCue = "صدای سِ در کلماتی مثل مثلث و ثریا",
            forms = LetterForms("ث", "ثـ", "ـثـ", "ـث"),
            characterTitle = "مثلث رنگی", characterEmoji = "🔺",
            exampleWord = "مثلث", exampleEmoji = "📐",
            exampleSentence = "مثلث سه تا ضلع و سه گوشه دارد.",
            tracingHint = "قایق ب با سه نقطه مثل ستاره در بالا!",
            accentColor = LavenderBerry
        ),
        PersianLetter(
            id = "zal", orderIndex = 32, chapterIndex = 4,
            glyph = "ذ", displayGlyph = "ذ", name = "ذال",
            phoneticCue = "صدای زِ در کلماتی مثل ذرت و گذر",
            forms = LetterForms("ذ", "ذ", "ـذ", "ـذ"),
            characterTitle = "ذرت طلایی", characterEmoji = "🌽",
            exampleWord = "ذرت", exampleEmoji = "🌽",
            exampleSentence = "ذرت بو داده خیلی خوشمزه است.",
            tracingHint = "شبیه د است با یک نقطه در بالا!",
            accentColor = SunnyMarigold
        )
    )

    val wordLessons: List<WordLesson> = listOf(
        WordLesson("w_ab", "آب", listOf("آ", "ب"), listOf("آ", "ب"), "💧", "آ + ب = آب", 1),
        WordLesson("w_baba", "بابا", listOf("با", "با"), listOf("ب", "ا", "ب", "ا"), "👨", "با + با = بابا", 1),
        WordLesson("w_madar", "مادر", listOf("ما", "دَر"), listOf("م", "ا", "د", "ر"), "👩", "ما + در = مادر", 1),
        WordLesson("w_sib", "سیب", listOf("سی", "ب"), listOf("س", "ی", "ب"), "🍎", "سی + ب = سیب", 1),
        WordLesson("w_nan", "نان", listOf("نا", "ن"), listOf("ن", "ا", "ن"), "🍞", "نا + ن = نان", 1),
        WordLesson("w_anar", "انار", listOf("اَ", "نار"), listOf("ا", "ن", "ا", "ر"), "🍎", "ا + نار = انار", 1),
        WordLesson("w_tut", "توت", listOf("تو", "ت"), listOf("ت", "و", "ت"), "🍓", "تو + ت = توت", 1),
        WordLesson("w_sabad", "سبد", listOf("سَ", "بَد"), listOf("س", "ب", "د"), "🧺", "س + بد = سبد", 1),
        WordLesson("w_gol", "گل", listOf("گُ", "ل"), listOf("گ", "ل"), "🌸", "گ + ل = گل", 2),
        WordLesson("w_baran", "باران", listOf("با", "ران"), listOf("ب", "ا", "ر", "ا", "ن"), "🌧️", "با + ران = باران", 2),
        WordLesson("w_ketab", "کتاب", listOf("کِ", "تاب"), listOf("ک", "ت", "ا", "ب"), "📖", "ک + تاب = کتاب", 2),
        WordLesson("w_parvaneh", "پروانه", listOf("پَر", "وا", "نِه"), listOf("پ", "ر", "و", "ا", "ن", "ه"), "🦋", "پر + وا + نه = پروانه", 2),
        WordLesson("w_derakht", "درخت", listOf("دِ", "رَخت"), listOf("د", "ر", "خ", "ت"), "🌳", "د + رخت = درخت", 3),
        WordLesson("w_khorshid", "خورشید", listOf("خور", "شید"), listOf("خ", "و", "ر", "ش", "ی", "د"), "🌞", "خور + شید = خورشید", 3),
        WordLesson("w_juje", "جوجه", listOf("جو", "جِه"), listOf("ج", "و", "ج", "ه"), "🐥", "جو + جه = جوجه", 3),
        WordLesson("w_asal", "عسل", listOf("عَ", "سَل"), listOf("ع", "س", "ل"), "🍯", "ع + سل = عسل", 4)
    )

    val sentenceLessons: List<SentenceLesson> = listOf(
        SentenceLesson("s_1", listOf("بابا", "آب", "داد."), "بابا آب داد.", "👨💧", "جمله اول کلاس اول!"),
        SentenceLesson("s_2", listOf("مادر", "نان", "آورد."), "مادر نان آورد.", "👩🍞", "مادر برای سفره نان آورد."),
        SentenceLesson("s_3", listOf("سارا", "سیب", "دارد."), "سارا سیب دارد.", "👧🍎", "یک سیب قرمز شیرین!"),
        SentenceLesson("s_4", listOf("باران", "روی", "گل", "بارید."), "باران روی گل بارید.", "🌧️🌸", "قطره‌های باران روی گل‌ها."),
        SentenceLesson("s_5", listOf("من", "کتاب", "می‌خوانم."), "من کتاب می‌خوانم.", "🧒📖", "خواندن داستان‌های قشنگ!"),
        SentenceLesson("s_6", listOf("پروانه", "روی", "گل", "نشست."), "پروانه روی گل نشست.", "🦋🌷", "پروانه رنگی روی گل!"),
        SentenceLesson("s_7", listOf("خورشید", "در", "آسمان", "است."), "خورشید در آسمان است.", "🌞☁️", "روز آفتابی و زیبا!"),
        SentenceLesson("s_8", listOf("درخت", "برگ", "سبز", "دارد."), "درخت برگ سبز دارد.", "🌳🍃", "باغ سرسبز بهاری!"),
        SentenceLesson("s_9", listOf("جوجه", "زرد", "دانه", "خورد."), "جوجه زرد دانه خورد.", "🐥🌾", "جوجه کوچولو دانه می‌خورد."),
        SentenceLesson("s_10", listOf("زنبور", "عسل", "شیرین", "ساخت."), "زنبور عسل شیرین ساخت.", "🐝🍯", "هدیه زنبور زرنگ!")
    )

    val badges: List<BadgeItem> = listOf(
        BadgeItem("b_first_letter", "اولین جوانه", "اولین نشانه الفبا را یاد گرفتی", "🌱", LeafGreen),
        BadgeItem("b_garden_1", "نگهبان باغ آفتاب", "هر ۸ نشانه باغ اول را کامل کردی", "☀️", SunnyMarigold),
        BadgeItem("b_writer", "خوش‌خط کوچک", "۵ بار خط‌کشی و نوشتن حروف را تمرین کردی", "✏️", SkyBlue),
        BadgeItem("b_speaker", "شکارچی حباب‌ها", "در بازی حباب‌های جادویی نشانه‌ها برنده شدی", "🫧", CoralPeach),
        BadgeItem("b_word_maker", "معمار کلمه‌ها", "۵ کلمه فارسی را با موفقیت ساختی", "🧱", SoftMint),
        BadgeItem("b_story_teller", "داستان‌ساز کوچک", "۳ جمله کامل فارسی ساختی", "📖", LavenderBerry),
        BadgeItem("b_streak_3", "قهرمان همیشگی", "۳ روز پیاپی به باغ الفبا سر زدی", "🔥", CoralPeach),
        BadgeItem("b_master_all", "فرمانروای باغ الفبا", "بیش از ۲۰ نشانه را با ستاره کامل کردی", "👑", SunnyMarigold)
    )

    fun findLetter(id: String): PersianLetter =
        letters.firstOrNull { it.id == id } ?: letters.first()
}
