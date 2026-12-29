package com.focuslearn.app.data.local.seed

import com.focuslearn.app.data.local.entity.CurrentAffairsEntity
import com.focuslearn.app.data.local.entity.VocabWordEntity
import com.focuslearn.app.domain.model.AffairsCategory
import java.security.MessageDigest
import java.time.LocalDate

object SeedData {

    fun hashKey(input: String): String {
        val normalized = input.trim().lowercase().replace(Regex("\\s+"), " ")
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * 30 high-frequency competitive-exam vocabulary words (3 days x 10 words/day)
     * tailored for SSC CGL, CHSL, MTS, Banking, and Railway exams.
     */
    val vocabularyWords: List<VocabWordEntity> = listOf(
        // ---------------- DAY 1 ----------------
        VocabWordEntity(
            word = "Abate",
            phonetic = "/əˈbeɪt/",
            partOfSpeech = "verb",
            englishMeaning = "To become less intense or widespread; to reduce in degree.",
            hindiMeaning = "कम होना, शांत करना, घटाना",
            synonyms = "diminish, subside, lessen, decline",
            antonyms = "intensify, escalate, increase, aggravate",
            exampleEn = "The monsoon winds began to abate by late evening.",
            exampleHi = "देर शाम तक मानसूनी हवाएँ कम होने लगीं।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Benevolent",
            phonetic = "/bəˈnɛvələnt/",
            partOfSpeech = "adjective",
            englishMeaning = "Well-meaning, kind, and generous toward others.",
            hindiMeaning = "दयालु, परोपकारी, उदार",
            synonyms = "kind, charitable, generous, compassionate",
            antonyms = "malevolent, cruel, selfish, unkind",
            exampleEn = "The benevolent teacher offered free extra classes to exam aspirants.",
            exampleHi = "दयालु शिक्षक ने परीक्षा अभ्यर्थियों को निःशुल्क अतिरिक्त कक्षाएँ दीं।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Candid",
            phonetic = "/ˈkændɪd/",
            partOfSpeech = "adjective",
            englishMeaning = "Truthful, straightforward, and frank in expression.",
            hindiMeaning = "स्पष्टवादी, निष्कपट, सच्चा",
            synonyms = "frank, honest, outspoken, sincere",
            antonyms = "evasive, deceitful, guarded, secretive",
            exampleEn = "She gave a candid review of her mock test preparation.",
            exampleHi = "उसने अपनी मॉक टेस्ट तैयारी की स्पष्ट समीक्षा दी।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Diligent",
            phonetic = "/ˈdɪlɪdʒənt/",
            partOfSpeech = "adjective",
            englishMeaning = "Showing persistent care and steady effort in one's work.",
            hindiMeaning = "परिश्रमी, मेहनती, लगनशील",
            synonyms = "industrious, hardworking, assiduous, thorough",
            antonyms = "lazy, negligent, careless, idle",
            exampleEn = "Diligent revision every morning improves long-term memory.",
            exampleHi = "हर सुबह लगन से दोहराव करने से दीर्घकालिक स्मृति बेहतर होती है।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Ephemeral",
            phonetic = "/ɪˈfɛmərəl/",
            partOfSpeech = "adjective",
            englishMeaning = "Lasting for a very short period of time.",
            hindiMeaning = "क्षणभंगुर, अल्पकालिक",
            synonyms = "fleeting, transient, brief, short-lived",
            antonyms = "permanent, enduring, eternal, lasting",
            exampleEn = "Social media fame can be ephemeral without real skill.",
            exampleHi = "वास्तविक कौशल के बिना सोशल मीडिया की प्रसिद्धि क्षणभंगुर हो सकती है।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Frugal",
            phonetic = "/ˈfruːɡəl/",
            partOfSpeech = "adjective",
            englishMeaning = "Careful and economical in spending money or resources.",
            hindiMeaning = "मितव्ययी, किफ़ायती",
            synonyms = "thrifty, economical, sparing, prudent",
            antonyms = "extravagant, lavish, wasteful, prodigal",
            exampleEn = "Students living in hostels often follow a frugal budget.",
            exampleHi = "छात्रावास में रहने वाले छात्र अक्सर किफ़ायती बजट का पालन करते हैं।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Gregarious",
            phonetic = "/ɡrɪˈɡɛəriəs/",
            partOfSpeech = "adjective",
            englishMeaning = "Fond of company; sociable and outgoing.",
            hindiMeaning = "मिलनसार, सामाजिक",
            synonyms = "sociable, outgoing, convivial, friendly",
            antonyms = "introverted, reserved, aloof, solitary",
            exampleEn = "His gregarious nature helped him lead the study group.",
            exampleHi = "उसके मिलनसार स्वभाव ने उसे अध्ययन समूह का नेतृत्व करने में मदद की।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Hinder",
            phonetic = "/ˈhɪndər/",
            partOfSpeech = "verb",
            englishMeaning = "To create difficulties for something, resulting in delay or obstruction.",
            hindiMeaning = "बाधा डालना, रोकना",
            synonyms = "obstruct, impede, hamper, delay",
            antonyms = "facilitate, assist, promote, encourage",
            exampleEn = "Frequent phone notifications hinder deep concentration.",
            exampleHi = "बार-बार आने वाले फ़ोन नोटिफिकेशन गहरी एकाग्रता में बाधा डालते हैं।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Inevitable",
            phonetic = "/ɪnˈɛvɪtəbəl/",
            partOfSpeech = "adjective",
            englishMeaning = "Certain to happen; impossible to avoid or prevent.",
            hindiMeaning = "अपरिहार्य, अटल, अनिवार्य",
            synonyms = "unavoidable, certain, inescapable, assured",
            antonyms = "avoidable, uncertain, preventable, optional",
            exampleEn = "With consistent practice, improvement becomes inevitable.",
            exampleHi = "निरंतर अभ्यास से सुधार अपरिहार्य हो जाता है।",
            dayNumber = 1
        ),
        VocabWordEntity(
            word = "Jubilant",
            phonetic = "/ˈdʒuːbɪlənt/",
            partOfSpeech = "adjective",
            englishMeaning = "Feeling or expressing great happiness and triumph.",
            hindiMeaning = "उल्लासित, अत्यंत प्रसन्न",
            synonyms = "joyful, exultant, elated, triumphant",
            antonyms = "miserable, despondent, gloomy, depressed",
            exampleEn = "The family was jubilant when the merit list was announced.",
            exampleHi = "मेरिट सूची घोषित होने पर परिवार अत्यंत प्रसन्न था।",
            dayNumber = 1
        ),

        // ---------------- DAY 2 ----------------
        VocabWordEntity(
            word = "Keen",
            phonetic = "/kiːn/",
            partOfSpeech = "adjective",
            englishMeaning = "Having or showing eagerness, enthusiasm, or sharp intellect.",
            hindiMeaning = "उत्सुक, तेज़, प्रखर",
            synonyms = "eager, enthusiastic, sharp, ardent",
            antonyms = "indifferent, apathetic, dull, reluctant",
            exampleEn = "She has a keen interest in Indian polity and constitutional law.",
            exampleHi = "उसे भारतीय राजव्यवस्था और संवैधानिक कानून में गहरी रुचि है।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Lucid",
            phonetic = "/ˈluːsɪd/",
            partOfSpeech = "adjective",
            englishMeaning = "Expressed clearly and easy to understand.",
            hindiMeaning = "स्पष्ट, सुबोध, सरल",
            synonyms = "clear, intelligible, coherent, transparent",
            antonyms = "obscure, ambiguous, confusing, vague",
            exampleEn = "The book provides a lucid explanation of monetary policy.",
            exampleHi = "यह पुस्तक मौद्रिक नीति की स्पष्ट व्याख्या प्रदान करती है।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Meticulous",
            phonetic = "/məˈtɪkjʊləs/",
            partOfSpeech = "adjective",
            englishMeaning = "Showing great attention to detail; very careful and precise.",
            hindiMeaning = "अत्यंत सावधान, सूक्ष्म, बारीक",
            synonyms = "careful, precise, thorough, scrupulous",
            antonyms = "careless, sloppy, negligent, hasty",
            exampleEn = "Meticulous note-taking saves hours during final exam week.",
            exampleHi = "सावधानी से बनाए गए नोट्स अंतिम परीक्षा सप्ताह में कई घंटे बचाते हैं।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Novice",
            phonetic = "/ˈnɒvɪs/",
            partOfSpeech = "noun",
            englishMeaning = "A person who is new to and inexperienced in a job or situation.",
            hindiMeaning = "नौसिखिया, नया सीखने वाला",
            synonyms = "beginner, learner, amateur, tyro",
            antonyms = "expert, veteran, master, professional",
            exampleEn = "Every topper once started as a novice learning basic concepts.",
            exampleHi = "हर टॉपर ने कभी बुनियादी अवधारणाएँ सीखने वाले नौसिखिये के रूप में शुरुआत की थी।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Obsolete",
            phonetic = "/ˌɒbsəˈliːt/",
            partOfSpeech = "adjective",
            englishMeaning = "No longer produced or used; out of date.",
            hindiMeaning = "अप्रचलित, पुराना",
            synonyms = "outdated, archaic, antiquated, defunct",
            antonyms = "modern, current, contemporary, up-to-date",
            exampleEn = "Digital payments have made many paper-based processes obsolete.",
            exampleHi = "डिजिटल भुगतान ने कई कागज़ी प्रक्रियाओं को अप्रचलित बना दिया है।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Pragmatic",
            phonetic = "/præɡˈmætɪk/",
            partOfSpeech = "adjective",
            englishMeaning = "Dealing with things sensibly and realistically in a practical way.",
            hindiMeaning = "व्यावहारिक, यथार्थवादी",
            synonyms = "practical, realistic, sensible, rational",
            antonyms = "idealistic, impractical, theoretical, utopian",
            exampleEn = "A pragmatic timetable balances study hours with proper rest.",
            exampleHi = "एक व्यावहारिक समय-सारिणी पढ़ाई के घंटों और उचित विश्राम में संतुलन रखती है।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Quell",
            phonetic = "/kwɛl/",
            partOfSpeech = "verb",
            englishMeaning = "To put an end to or suppress a disorder, rumor, or fear.",
            hindiMeaning = "दबाना, शांत करना, समाप्त करना",
            synonyms = "suppress, subdue, calm, extinguish",
            antonyms = "incite, provoke, aggravate, stir",
            exampleEn = "The official notice helped quell rumors about the exam date.",
            exampleHi = "आधिकारिक सूचना ने परीक्षा तिथि से जुड़ी अफवाहों को शांत करने में मदद की।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Resilient",
            phonetic = "/rɪˈzɪliənt/",
            partOfSpeech = "adjective",
            englishMeaning = "Able to recover quickly from difficult conditions or setbacks.",
            hindiMeaning = "लचीला, विपरीत परिस्थिति में टिके रहने वाला",
            synonyms = "tough, adaptable, hardy, persistent",
            antonyms = "fragile, weak, vulnerable, rigid",
            exampleEn = "Resilient aspirants treat a low mock score as feedback, not defeat.",
            exampleHi = "सशक्त अभ्यर्थी कम मॉक स्कोर को हार नहीं बल्कि सुधार के संकेत के रूप में लेते हैं।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Scrutinize",
            phonetic = "/ˈskruːtɪnaɪz/",
            partOfSpeech = "verb",
            englishMeaning = "To examine or inspect closely and thoroughly.",
            hindiMeaning = "बारीकी से जाँच करना, परीक्षण करना",
            synonyms = "examine, inspect, analyze, investigate",
            antonyms = "ignore, overlook, neglect, glance",
            exampleEn = "Always scrutinize each option carefully before marking the MCQ.",
            exampleHi = "MCQ पर निशान लगाने से पहले प्रत्येक विकल्प की बारीकी से जाँच करें।",
            dayNumber = 2
        ),
        VocabWordEntity(
            word = "Tenacious",
            phonetic = "/tɪˈneɪʃəs/",
            partOfSpeech = "adjective",
            englishMeaning = "Holding firmly to a purpose or course of action; determined.",
            hindiMeaning = "दृढ़ निश्चयी, अडिग",
            synonyms = "persistent, determined, resolute, steadfast",
            antonyms = "weak, yielding, hesitant, fickle",
            exampleEn = "Her tenacious effort helped her clear the examination in one attempt.",
            exampleHi = "उसके दृढ़ प्रयास ने उसे पहले ही प्रयास में परीक्षा पास करने में मदद की।",
            dayNumber = 2
        ),

        // ---------------- DAY 3 ----------------
        VocabWordEntity(
            word = "Ubiquitous",
            phonetic = "/juːˈbɪkwɪtəs/",
            partOfSpeech = "adjective",
            englishMeaning = "Present, appearing, or found everywhere.",
            hindiMeaning = "सर्वव्यापी, हर जगह मौजूद",
            synonyms = "omnipresent, pervasive, universal, widespread",
            antonyms = "rare, scarce, uncommon, sporadic",
            exampleEn = "UPI QR codes have become ubiquitous across Indian markets.",
            exampleHi = "यूपीआई क्यूआर कोड भारतीय बाजारों में सर्वव्यापी हो गए हैं।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Venerate",
            phonetic = "/ˈvɛnəreɪt/",
            partOfSpeech = "verb",
            englishMeaning = "To regard with great respect and deep reverence.",
            hindiMeaning = "अत्यधिक सम्मान करना, आदर करना",
            synonyms = "revere, respect, honor, esteem",
            antonyms = "despise, disrespect, scorn, mock",
            exampleEn = "Citizens venerate leaders who serve the nation selflessly.",
            exampleHi = "नागरिक उन नेताओं का सम्मान करते हैं जो निःस्वार्थ देश की सेवा करते हैं।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Wary",
            phonetic = "/ˈwɛəri/",
            partOfSpeech = "adjective",
            englishMeaning = "Feeling or showing caution about possible dangers or errors.",
            hindiMeaning = "सतर्क, सावधान, चौकन्ना",
            synonyms = "cautious, watchful, alert, vigilant",
            antonyms = "careless, reckless, heedless, trusting",
            exampleEn = "Be wary of negative marking in competitive exams.",
            exampleHi = "प्रतियोगी परीक्षाओं में नेगेटिव मार्किंग से सतर्क रहें।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Zealous",
            phonetic = "/ˈzɛləs/",
            partOfSpeech = "adjective",
            englishMeaning = "Having or showing great energy, passion, or enthusiasm.",
            hindiMeaning = "उत्साही, जोशीला, समर्पित",
            synonyms = "passionate, fervent, enthusiastic, devoted",
            antonyms = "apathetic, indifferent, unenthusiastic, lazy",
            exampleEn = "Zealous learners review their mistakes after every quiz.",
            exampleHi = "उत्साही विद्यार्थी हर क्विज़ के बाद अपनी गलतियों की समीक्षा करते हैं।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Alleviate",
            phonetic = "/əˈliːvieɪt/",
            partOfSpeech = "verb",
            englishMeaning = "To make suffering, deficiency, or a problem less severe.",
            hindiMeaning = "कम करना, हल्का करना, राहत देना",
            synonyms = "ease, relieve, mitigate, reduce",
            antonyms = "aggravate, worsen, intensify, exacerbate",
            exampleEn = "Short breathing breaks alleviate exam anxiety effectively.",
            exampleHi = "छोटे श्वास विराम परीक्षा की चिंता को प्रभावी ढंग से कम करते हैं।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Bolster",
            phonetic = "/ˈboʊlstər/",
            partOfSpeech = "verb",
            englishMeaning = "To support, strengthen, or prop up something.",
            hindiMeaning = "मजबूत करना, सहारा देना, समर्थन करना",
            synonyms = "strengthen, support, reinforce, boost",
            antonyms = "weaken, undermine, diminish, hinder",
            exampleEn = "Daily reading bolsters both vocabulary and comprehension speed.",
            exampleHi = "दैनिक पठन शब्दावली और समझ की गति दोनों को मजबूत करता है।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Coherent",
            phonetic = "/koʊˈhɪərənt/",
            partOfSpeech = "adjective",
            englishMeaning = "Logical, well-organized, and consistent.",
            hindiMeaning = "सुसंगत, तार्किक, स्पष्ट",
            synonyms = "logical, consistent, clear, orderly",
            antonyms = "incoherent, disjointed, confused, illogical",
            exampleEn = "Writing a coherent essay requires a clear introduction and conclusion.",
            exampleHi = "सुसंगत निबंध लिखने के लिए स्पष्ट भूमिका और निष्कर्ष आवश्यक है।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Eradicate",
            phonetic = "/ɪˈrædɪkeɪt/",
            partOfSpeech = "verb",
            englishMeaning = "To destroy completely or put an end to something undesirable.",
            hindiMeaning = "जड़ से मिटाना, उन्मूलन करना",
            synonyms = "eliminate, abolish, remove, exterminate",
            antonyms = "preserve, establish, promote, sustain",
            exampleEn = "Public health campaigns aim to eradicate preventable diseases.",
            exampleHi = "जन स्वास्थ्य अभियानों का उद्देश्य रोकथाम योग्य बीमारियों को जड़ से मिटाना है।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Mitigate",
            phonetic = "/ˈmɪtɪɡeɪt/",
            partOfSpeech = "verb",
            englishMeaning = "To make less severe, serious, or painful.",
            hindiMeaning = "गंभीरता कम करना, शांत करना",
            synonyms = "lessen, reduce, soften, alleviate",
            antonyms = "intensify, aggravate, worsen, heighten",
            exampleEn = "Early planning helps mitigate last-minute stress.",
            exampleHi = "समय पर योजना बनाना अंतिम समय के तनाव को कम करने में मदद करता है।",
            dayNumber = 3
        ),
        VocabWordEntity(
            word = "Plausible",
            phonetic = "/ˈplɔːzəbəl/",
            partOfSpeech = "adjective",
            englishMeaning = "Seeming reasonable, believable, or probable.",
            hindiMeaning = "विश्वसनीय, संभावित, तर्कसंगत",
            synonyms = "believable, reasonable, credible, likely",
            antonyms = "implausible, unlikely, unbelievable, absurd",
            exampleEn = "He offered a plausible explanation for the economic trend.",
            exampleHi = "उसने आर्थिक प्रवृत्ति के लिए एक तर्कसंगत व्याख्या प्रस्तुत की।",
            dayNumber = 3
        )
    )

    /**
     * Static verified reference items for offline first-launch usability (never fabricated news).
     * Live daily current affairs are fetched from BuildConfig.CURRENT_AFFAIRS_API_URL or official RSS.
     */
    fun verifiedStarterAffairs(): List<CurrentAffairsEntity> {
        val today = LocalDate.now().toString()
        val now = System.currentTimeMillis()
        val raw = listOf(
            Triple(
                "UPI (Unified Payments Interface) — NPCI Digital Payments Architecture",
                AffairsCategory.ECONOMY.name,
                "https://www.npci.org.in"
            ) to CurrentAffairsEntity(
                dedupeHash = hashKey("npci-upi-reference-architecture"),
                title = "UPI (Unified Payments Interface) — Key Facts for Banking & SSC",
                category = AffairsCategory.ECONOMY.name,
                examTags = "Banking|SSC CGL|SSC CHSL|Railway",
                summaryEn = "Reference overview: Unified Payments Interface (UPI) is India's instant real-time payment system developed by the National Payments Corporation of India (NPCI) and regulated by the Reserve Bank of India (RBI). Connect the live feed in Settings for today's breaking news.",
                summaryHi = "संदर्भ सार: यूनिफाइड पेमेंट्स इंटरफेस (UPI) भारतीय राष्ट्रीय भुगतान निगम (NPCI) द्वारा विकसित और भारतीय रिज़र्व बैंक (RBI) द्वारा विनियमित भारत की त्वरित रीयल-टाइम भुगतान प्रणाली है। आज के ताज़ा समाचारों के लिए लाइव फ़ीड सिंक करें।",
                keyFacts = "• Developer: National Payments Corporation of India (NPCI)\n• Regulator: Reserve Bank of India (RBI)\n• Launched: April 2016\n• Key Feature: Instant 24x7 inter-bank transfer via mobile",
                mcqQuestion = "Which organization developed the Unified Payments Interface (UPI) in India?",
                mcqOptions = "SEBI|NPCI|NABARD|IRDAI",
                mcqCorrectIndex = 1,
                mcqExplanation = "UPI was developed by the National Payments Corporation of India (NPCI) in 2016 under RBI oversight.",
                sourceName = "NPCI (Verified Reference)",
                sourceUrl = "https://www.npci.org.in",
                publishedDate = today,
                updatedAt = now
            ),
            Triple(
                "ISRO Aditya-L1 & Chandrayaan — Core Space Facts",
                AffairsCategory.SCIENCE_TECH.name,
                "https://www.isro.gov.in"
            ) to CurrentAffairsEntity(
                dedupeHash = hashKey("isro-core-missions-reference"),
                title = "ISRO Flagship Missions: Chandrayaan-3 & Aditya-L1 Revision Note",
                category = AffairsCategory.SCIENCE_TECH.name,
                examTags = "SSC CGL|SSC MTS|Railway|Bihar Govt",
                summaryEn = "Reference overview: Chandrayaan-3 achieved India's first soft landing near the Moon's south pole on 23 August 2023 (celebrated as National Space Day). Aditya-L1 is India's first space-based solar observatory stationed at Lagrange Point L1.",
                summaryHi = "संदर्भ सार: चंद्रयान-3 ने 23 अगस्त 2023 को चंद्रमा के दक्षिणी ध्रुव के पास भारत की पहली सफल सॉफ्ट लैंडिंग की (जिसे राष्ट्रीय अंतरिक्ष दिवस के रूप में मनाया जाता है)। आदित्य-L1 भारत की पहली अंतरिक्ष-आधारित सौर वेधशाला है।",
                keyFacts = "• Chandrayaan-3 landing date: 23 August 2023 (National Space Day)\n• Lander: Vikram | Rover: Pragyan\n• Landing site named: Shiv Shakti Point\n• Aditya-L1 orbit: Halo orbit around Sun-Earth L1 point",
                mcqQuestion = "Which date is observed as National Space Day in India to commemorate Chandrayaan-3's landing?",
                mcqOptions = "15 August|23 August|14 July|26 January",
                mcqCorrectIndex = 1,
                mcqExplanation = "23 August was declared National Space Day in India following Chandrayaan-3's soft landing on 23 August 2023.",
                sourceName = "ISRO (Verified Reference)",
                sourceUrl = "https://www.isro.gov.in",
                publishedDate = today,
                updatedAt = now
            ),
            Triple(
                "RBI Monetary Policy Committee (MPC) Structure",
                AffairsCategory.ECONOMY.name,
                "https://www.rbi.org.in"
            ) to CurrentAffairsEntity(
                dedupeHash = hashKey("rbi-mpc-structure-reference"),
                title = "RBI Monetary Policy Committee (MPC) — Composition & Mandate",
                category = AffairsCategory.ECONOMY.name,
                examTags = "Banking|SSC CGL|SSC CHSL",
                summaryEn = "Reference overview: The Monetary Policy Committee (MPC) of India was constituted under Section 45ZB of the RBI Act, 1934 to determine the policy interest rate (Repo Rate) required to achieve the inflation target.",
                summaryHi = "संदर्भ सार: भारत की मौद्रिक नीति समिति (MPC) का गठन RBI अधिनियम, 1934 की धारा 45ZB के तहत मुद्रास्फीति लक्ष्य प्राप्त करने के लिए नीतिगत ब्याज दर (रेपो दर) तय करने हेतु किया गया था।",
                keyFacts = "• Total members: 6 (3 from RBI + 3 appointed by Central Govt)\n• Chairperson: RBI Governor (casting vote on tie)\n• Legal basis: Section 45ZB of RBI Act, 1934\n• Target inflation band: 4% (+/- 2%)",
                mcqQuestion = "How many total members are there in India's Monetary Policy Committee (MPC)?",
                mcqOptions = "4|5|6|8",
                mcqCorrectIndex = 2,
                mcqExplanation = "The MPC consists of 6 members: 3 officials from the Reserve Bank of India and 3 external members appointed by the Government of India.",
                sourceName = "RBI (Verified Reference)",
                sourceUrl = "https://www.rbi.org.in",
                publishedDate = today,
                updatedAt = now
            ),
            Triple(
                "Constitutional Provisions — Finance Commission of India",
                AffairsCategory.NATIONAL.name,
                "https://pib.gov.in"
            ) to CurrentAffairsEntity(
                dedupeHash = hashKey("finance-commission-article-280"),
                title = "Finance Commission of India — Article 280 Revision Note",
                category = AffairsCategory.NATIONAL.name,
                examTags = "SSC CGL|SSC CHSL|Bihar Govt|Railway",
                summaryEn = "Reference overview: Under Article 280 of the Constitution of India, the President constitutes a Finance Commission every five years (or earlier) to recommend tax devolution and grants-in-aid between the Union and the States.",
                summaryHi = "संदर्भ सार: भारतीय संविधान के अनुच्छेद 280 के तहत राष्ट्रपति प्रत्येक पाँच वर्ष (या उससे पहले) केंद्र और राज्यों के बीच कर वितरण की सिफारिश हेतु वित्त आयोग का गठन करते हैं।",
                keyFacts = "• Constitutional Article: Article 280\n• Constituted by: President of India\n• Nature: Quasi-judicial constitutional body\n• Tenure: Usually every 5 years",
                mcqQuestion = "Which Article of the Indian Constitution provides for the Finance Commission?",
                mcqOptions = "Article 263|Article 280|Article 312|Article 324",
                mcqCorrectIndex = 1,
                mcqExplanation = "Article 280 empowers the President of India to constitute the Finance Commission to recommend financial relations between the Centre and States.",
                sourceName = "PIB / Constitution of India (Verified Reference)",
                sourceUrl = "https://pib.gov.in",
                publishedDate = today,
                updatedAt = now
            )
        )
        return raw.map { it.second }
    }
}
