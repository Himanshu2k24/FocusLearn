package com.focuslearn.app.data.local.gk

import com.focuslearn.app.domain.model.CramFact
import com.focuslearn.app.domain.model.GkChapter
import com.focuslearn.app.domain.model.GkMcq
import com.focuslearn.app.domain.model.MindMapBranch
import com.focuslearn.app.domain.model.MindMapItem

object GkChaptersRepository {
    val allChapters: List<GkChapter> = listOf(PolityChapter1Data.chapter)

    fun getChapterById(id: String): GkChapter? = allChapters.find { it.id == id }
}

object PolityChapter1Data {

    val chapter = GkChapter(
        id = "polity_lec1",
        subject = "Polity",
        lectureNumber = 1,
        title = "Making of the Constitution",
        titleHi = "संविधान का निर्माण",
        subtitle = "Timeline • Cabinet Mission • Interim Govt • Committees • Drafting • Adoption • 75 MCQs",
        mindMapRoot = listOf(
            // BRANCH 1: Basics & Forms of Government
            MindMapBranch(
                id = "basics",
                title = "Basics & Forms of Government",
                titleHi = "मौलिक अवधारणाएँ एवं सरकार के रूप",
                badge = "FOUNDATION",
                colorKey = "indigo",
                nodes = listOf(
                    MindMapItem(
                        label = "Origin of Written Constitution",
                        detail = "USA (1787) started the tradition of a written Constitution. USA Independence: 4 July 1776.",
                        detailHi = "संविधान की परंपरा USA (1787) से शुरू हुई। USA स्वतंत्रता: 4 जुलाई 1776।",
                        highlight = "USA • 1787"
                    ),
                    MindMapItem(
                        label = "Democracy vs Constitution",
                        detail = "All democratic countries likely have a Constitution, but not every country with a Constitution is democratic.",
                        detailHi = "सभी लोकतांत्रिक देशों में संविधान होने की संभावना होती है, पर हर संविधान वाला देश लोकतांत्रिक हो यह ज़रूरी नहीं।",
                        highlight = "CORE RULE"
                    ),
                    MindMapItem(
                        label = "4 Forms of Government",
                        detail = "Communist, Oligarchic, Monarchic, Totalitarian",
                        detailHi = "साम्यवादी, अल्पतंत्र, राजशाही, सर्वसत्तावादी",
                        highlight = "4 TYPES",
                        subItems = listOf(
                            "Communist (साम्यवादी): Means of production controlled by govt → e.g. China",
                            "Oligarchic (अल्पतंत्र): Ruled by a few → e.g. China, Russia",
                            "Monarchic (राजशाही): Ruled by King/Monarch → e.g. Saudi Arabia, UK",
                            "Totalitarian (सर्वसत्तावादी): Total control over citizens' lives → e.g. North Korea"
                        )
                    )
                )
            ),

            // BRANCH 2: Demand Timeline & British Offers
            MindMapBranch(
                id = "timeline",
                title = "Demand Timeline & British Offers",
                titleHi = "संविधान सभा की माँग एवं ब्रिटिश प्रस्ताव",
                badge = "1928–1946",
                colorKey = "teal",
                nodes = listOf(
                    MindMapItem(
                        label = "1928 — Nehru Report",
                        detail = "Early draft of Indian Constitution submitted by All Parties Conference at Lucknow, chaired by Motilal Nehru.",
                        detailHi = "मोतीलाल नेहरू की अध्यक्षता में लखनऊ सर्वदलीय सम्मेलन में नेहरू रिपोर्ट प्रस्तुत की गई।",
                        highlight = "1928"
                    ),
                    MindMapItem(
                        label = "1934 — M. N. Roy",
                        detail = "First proposed the idea of a Constituent Assembly for India.",
                        detailHi = "एम. एन. रॉय ने पहली बार भारत के लिए संविधान सभा का विचार रखा।",
                        highlight = "1934"
                    ),
                    MindMapItem(
                        label = "1935 — INC Official Demand",
                        detail = "Indian National Congress officially demanded a Constituent Assembly.",
                        detailHi = "कांग्रेस ने आधिकारिक तौर पर संविधान सभा की माँग की।",
                        highlight = "1935"
                    ),
                    MindMapItem(
                        label = "1938 — Jawaharlal Nehru Declaration",
                        detail = "Declared free India's Constitution must be framed without outside interference, by a Constituent Assembly elected on adult franchise.",
                        detailHi = "बिना बाहरी हस्तक्षेप के वयस्क मताधिकार पर निर्वाचित संविधान सभा द्वारा संविधान निर्माण की घोषणा।",
                        highlight = "1938"
                    ),
                    MindMapItem(
                        label = "Rejected British Offers (WW-II: 1939–45)",
                        detail = "Rejected because INC demanded Purna Swaraj, while British offered Dominion Status.",
                        detailHi = "अस्वीकार क्योंकि कांग्रेस ने पूर्ण स्वराज माँगा, अंग्रेजों ने अधिराज्य (Dominion Status) दिया।",
                        highlight = "REJECTED",
                        subItems = listOf(
                            "1940 — August Offer (Lord Linlithgow)",
                            "1942 — Cripps Proposal (Sir Richard Stafford Cripps)",
                            "1945 — Wavell Plan (Lord Wavell)"
                        )
                    ),
                    MindMapItem(
                        label = "1946 — Cabinet Mission Plan (ACCEPTED)",
                        detail = "Only plan accepted by BOTH Congress & Muslim League. 3 British Cabinet members.",
                        detailHi = "कांग्रेस और मुस्लिम लीग दोनों द्वारा स्वीकृत एकमात्र योजना। 3 कैबिनेट सदस्य।",
                        highlight = "ACCEPTED",
                        subItems = listOf(
                            "Pethick-Lawrence (Chairman / अध्यक्ष)",
                            "Stafford Cripps",
                            "A. V. Alexander"
                        )
                    )
                )
            ),

            // BRANCH 3: Cabinet Mission Seats & Elections
            MindMapBranch(
                id = "seats",
                title = "Seats, Allocation & Elections",
                titleHi = "सीटें, आवंटन एवं चुनाव प्रणाली",
                badge = "389 → 299",
                colorKey = "amber",
                nodes = listOf(
                    MindMapItem(
                        label = "Total Seats: 389 (Pre-Partition)",
                        detail = "Partly elected (296) + Partly nominated (93).",
                        detailHi = "आंशिक रूप से निर्वाचित (296) + आंशिक रूप से मनोनीत (93)।",
                        highlight = "389",
                        subItems = listOf(
                            "296 Elected → British India: 292 (11 Governor's Provinces) + 4 (Chief Commissioner's Provinces)",
                            "93 Nominated → Princely States (nominated by their rulers)",
                            "Ratio: 1 seat per 1 million (10 lakh) population",
                            "3 Principal Communities: Muslims, Sikhs, General"
                        )
                    ),
                    MindMapItem(
                        label = "Election Method (July–Aug 1946)",
                        detail = "Indirect elections via Proportional Representation + Single Transferable Vote (PR + STV).",
                        detailHi = "अप्रत्यक्ष चुनाव: आनुपातिक प्रतिनिधित्व + एकल संक्रमणीय मत।",
                        highlight = "INDIRECT"
                    ),
                    MindMapItem(
                        label = "Post-Partition Seats: 299",
                        detail = "After Muslim League boycott & partition. Highest membership on 31 Dec 1947: United Provinces.",
                        detailHi = "विभाजन के बाद 299 सीटें। 31 दिसंबर 1947 को सर्वाधिक सीटें: संयुक्त प्रांत (UP)।",
                        highlight = "299"
                    ),
                    MindMapItem(
                        label = "Legal Recognition",
                        detail = "Recognised by Section 8(1) of the Indian Independence Act, 1947. 562 princely states integrated after independence.",
                        detailHi = "भारतीय स्वतंत्रता अधिनियम 1947 की धारा 8(1) द्वारा मान्यता। 562 रियासतों का एकीकरण।",
                        highlight = "SEC 8(1)"
                    )
                )
            ),

            // BRANCH 4: Interim Government (1946)
            MindMapBranch(
                id = "interim",
                title = "Interim Government (1946)",
                titleHi = "अंतरिम सरकार (1946)",
                badge = "2 SEP 1946",
                colorKey = "purple",
                nodes = listOf(
                    MindMapItem(
                        label = "Key Dates & Top Heads",
                        detail = "Announced: 24 Aug 1946 | Formed: 2 Sep 1946 | Lasted till: 15 Aug 1947.",
                        detailHi = "घोषणा: 24 अगस्त 1946 | गठन: 2 सितंबर 1946 | कार्यकाल: 15 अगस्त 1947 तक।",
                        highlight = "TOP HEADS",
                        subItems = listOf(
                            "President of Executive Council (Viceroy): Viscount Wavell (till Feb 1947), then Lord Mountbatten",
                            "Commander-in-Chief: Sir Claude Auchinleck"
                        )
                    ),
                    MindMapItem(
                        label = "12 Ministers & Portfolios (INC vs ML)",
                        detail = "Memorize all 12 portfolios — heavily asked in SSC!",
                        detailHi = "सभी 12 मंत्री और उनके विभाग (SSC के लिए अति महत्वपूर्ण)।",
                        highlight = "12 MINISTERS",
                        subItems = listOf(
                            "Vice President, External Affairs & Commonwealth → Jawaharlal Nehru (INC)",
                            "Home Affairs, Info & Broadcasting → Sardar Vallabhbhai Patel (INC)",
                            "Agriculture & Food → Dr. Rajendra Prasad (INC)",
                            "Commerce → Ibrahim Ismail Chundrigar (ML)",
                            "Defence → Baldev Singh (INC)",
                            "Finance → Liaquat Ali Khan (ML, 1st PM of Pakistan)",
                            "Health → Ghazanfar Ali Khan (ML)",
                            "Labour → Jagjivan Ram (INC)",
                            "Law → Jogendra Nath Mandal (ML)",
                            "Education & Arts → C. Rajagopalachari (INC)",
                            "Railways, Communication, Post & Air → Abdur Rab Nishtar (ML)",
                            "Industries & Supplies → John Mathai (INC)"
                        )
                    )
                )
            ),

            // BRANCH 5: Working & Objective Resolution
            MindMapBranch(
                id = "working",
                title = "Working & Objective Resolution",
                titleHi = "कार्यप्रणाली एवं उद्देश्य प्रस्ताव",
                badge = "9 DEC 1946",
                colorKey = "blue",
                nodes = listOf(
                    MindMapItem(
                        label = "1st Meeting: 9 December 1946",
                        detail = "211 members present on Day 1. Muslim League boycotted.",
                        detailHi = "पहली बैठक 9 दिसंबर 1946 को हुई; 211 सदस्य उपस्थित थे।",
                        highlight = "211 PRESENT"
                    ),
                    MindMapItem(
                        label = "Key Office Bearers",
                        detail = "Temporary President → Permanent President → Two Vice Presidents.",
                        detailHi = "अस्थायी अध्यक्ष, स्थायी अध्यक्ष एवं दो उपाध्यक्ष।",
                        highlight = "LEADERS",
                        subItems = listOf(
                            "Temporary President: Dr. Sachchidananda Sinha",
                            "Permanent President (Constituent Body): Dr. Rajendra Prasad",
                            "Chairman (Legislative Body): G. V. Mavalankar",
                            "Vice Presidents (2): H. C. Mukherjee & V. T. Krishnamachari",
                            "Constitutional Advisor: B. N. Rau",
                            "Secretary of Constituent Assembly: H. V. R. Iyengar",
                            "Chief Draftsman: S. N. Mukherjee"
                        )
                    ),
                    MindMapItem(
                        label = "Objective Resolution",
                        detail = "Moved by Jawaharlal Nehru on 13 Dec 1946 → Unanimously adopted on 22 Jan 1947.",
                        detailHi = "13 दिसंबर 1946 को नेहरू द्वारा प्रस्तुत → 22 जनवरी 1947 को सर्वसम्मति से स्वीकृत।",
                        highlight = "13 DEC → 22 JAN"
                    )
                )
            ),

            // BRANCH 6: Committees (8 Major + 13 Minor)
            MindMapBranch(
                id = "committees",
                title = "Committees (8 Major + 13 Minor)",
                titleHi = "समितियाँ (8 प्रमुख + 13 लघु)",
                badge = "8 + 13",
                colorKey = "emerald",
                nodes = listOf(
                    MindMapItem(
                        label = "Jawaharlal Nehru (3 Major + 1 Minor)",
                        detail = "Anything with 'Union' or 'States' + Special Draft Exam Committee.",
                        detailHi = "'संघ' (Union) और 'राज्य' (States) से जुड़ी समितियाँ।",
                        highlight = "NEHRU",
                        subItems = listOf(
                            "Union Powers Committee",
                            "Union Constitution Committee",
                            "States Committee",
                            "Special Committee to Examine Draft Constitution (Minor)"
                        )
                    ),
                    MindMapItem(
                        label = "Sardar Vallabhbhai Patel (2 Major)",
                        detail = "Provinces + Fundamental Rights, Minorities, Tribal & Excluded Areas.",
                        detailHi = "प्रांतीय संविधान एवं मौलिक अधिकार/अल्पसंख्यक/जनजातीय सलाहकार समिति।",
                        highlight = "PATEL",
                        subItems = listOf(
                            "Provincial Constitution Committee",
                            "Advisory Committee on FR, Minorities, Tribal & Excluded Areas",
                            "↳ FR Sub-Committee: J. B. Kripalani",
                            "↳ Minorities Sub-Committee: H. C. Mukherjee",
                            "↳ Tribal & Excluded Areas Sub-Committee: A. V. Thakkar",
                            "↳ NE Frontier Tribal Areas & Assam Excluded: Gopinath Bardoloi"
                        )
                    ),
                    MindMapItem(
                        label = "Dr. Rajendra Prasad (2 Major + 2 Minor)",
                        detail = "Rules, Steering, Finance & Staff, and National Flag.",
                        detailHi = "प्रक्रिया नियम, संचालन, वित्त एवं कर्मचारी, राष्ट्रीय ध्वज।",
                        highlight = "PRASAD",
                        subItems = listOf(
                            "Rules of Procedure Committee (Major)",
                            "Steering Committee (Major)",
                            "Finance and Staff Committee (Minor)",
                            "Ad-hoc Committee on the National Flag (Minor)"
                        )
                    ),
                    MindMapItem(
                        label = "Other Important Minor Committees",
                        detail = "Frequently tested matching questions in SSC CGL/Steno/DP!",
                        detailHi = "SSC में बार-बार पूछे जाने वाले अध्यक्ष।",
                        highlight = "MINOR",
                        subItems = listOf(
                            "Drafting Committee (Major) → Dr. B. R. Ambedkar",
                            "Credentials Committee → Alladi Krishnaswami Ayyar",
                            "House Committee → B. Pattabhi Sitaramayya",
                            "Chief Commissioners' Provinces → B. Pattabhi Sitaramayya",
                            "Order of Business Committee → Dr. K. M. Munshi",
                            "Functions of Constituent Assembly → G. V. Mavalankar",
                            "Ad-hoc Committee on Supreme Court → S. Varadachariar",
                            "Ad-hoc Committee on Citizenship → S. Varadachariar",
                            "Expert Committee on Financial Provisions → Nalini Ranjan Sarkar",
                            "Linguistic Provinces Commission → S. K. Dhar",
                            "Press Gallery Committee → Usha Nath Sen"
                        )
                    )
                )
            ),

            // BRANCH 7: Drafting Committee & 3 Readings
            MindMapBranch(
                id = "drafting",
                title = "Drafting Committee & 3 Readings",
                titleHi = "प्रारूप समिति एवं 3 वाचन",
                badge = "7 MEMBERS",
                colorKey = "rose",
                nodes = listOf(
                    MindMapItem(
                        label = "Formation & Sitting",
                        detail = "Set up: 29 Aug 1947 | 1st meeting: 30 Aug 1947 | Sat for: 141 days.",
                        detailHi = "स्थापना: 29 अगस्त 1947 | पहली बैठक: 30 अगस्त 1947 | कुल बैठक: 141 दिन।",
                        highlight = "29 AUG 1947"
                    ),
                    MindMapItem(
                        label = "All 7 Members (+ 2 Replacements)",
                        detail = "Trick: Ambedkar, Munshi, Saadullah, Ayyar, Ayyangar, Madhava, TTK.",
                        detailHi = "2 प्रतिस्थापन ज़रूर याद रखें: मित्तर→माधव, खैतान→कृष्णामाचारी।",
                        highlight = "7 NAMES",
                        subItems = listOf(
                            "1. Dr. B. R. Ambedkar (Chairman / 1st Law Minister)",
                            "2. K. M. Munshi",
                            "3. Muhammad Saadullah",
                            "4. Alladi Krishnaswami Ayyar",
                            "5. N. Gopalaswami Ayyangar (Note: Article 370)",
                            "6. N. Madhava Rao (replaced B. L. Mitter — resigned)",
                            "7. T. T. Krishnamachari (replaced D. P. Khaitan — died)"
                        )
                    ),
                    MindMapItem(
                        label = "3 Drafts Published",
                        detail = "1st Draft → 2nd Draft → Final Draft.",
                        detailHi = "संविधान सभा के 3 प्रारूप।",
                        highlight = "1948",
                        subItems = listOf(
                            "1st Draft: 21 Feb 1948 (8 months given for public discussion)",
                            "2nd Draft: 21 Oct 1948",
                            "Final Draft introduced by Ambedkar: 4 Nov 1948"
                        )
                    ),
                    MindMapItem(
                        label = "3 Readings of Constitution",
                        detail = "4 Nov 1948 → 26 Nov 1949.",
                        detailHi = "संविधान के तीन वाचन।",
                        highlight = "3 READINGS",
                        subItems = listOf(
                            "1st Reading: 4–9 Nov 1948 (5 days)",
                            "2nd Reading: 15 Nov 1948 – 17 Oct 1949 (10 months 3 days)",
                            "3rd Reading: 14–26 Nov 1949 (Completed & Adopted on 26 Nov 1949)"
                        )
                    )
                )
            ),

            // BRANCH 8: Adoption, Enforcement & Sessions
            MindMapBranch(
                id = "adoption",
                title = "Sessions, Adoption & Enforcement",
                titleHi = "सत्र, अंगीकरण एवं लागू होना",
                badge = "26 JAN 1950",
                colorKey = "indigo",
                nodes = listOf(
                    MindMapItem(
                        label = "Mega Numbers (Rat Jao!)",
                        detail = "11 sessions • 165 days • 2 yrs 11 mos 18 days • ₹64 lakhs budget.",
                        detailHi = "11 सत्र • 165 दिन • 2 वर्ष 11 माह 18 दिन • ₹64 लाख खर्च।",
                        highlight = "11 | 165 | 2-11-18",
                        subItems = listOf(
                            "1st Session: 9–23 Dec 1946",
                            "5th Session: 14–30 Aug 1947",
                            "10th Session: 6–17 Oct 1949",
                            "11th (Last) Session: 14–26 Nov 1949",
                            "Signed on 24 Jan 1950 by 284 members (incl. 15 women)"
                        )
                    ),
                    MindMapItem(
                        label = "Adopted: 26 Nov 1949 (Constitution Day)",
                        detail = "Provisions enforced immediately on 26 Nov 1949:",
                        detailHi = "26 नवंबर 1949 को तुरंत लागू प्रावधान:",
                        highlight = "26 NOV 1949",
                        subItems = listOf(
                            "Citizenship (Articles 5–9)",
                            "Elections (Articles 324–329)",
                            "Provisional Parliament"
                        )
                    ),
                    MindMapItem(
                        label = "Enforced: 26 Jan 1950 (Republic Day)",
                        detail = "Chosen because Purna Swaraj Day was celebrated on 26 Jan 1930 after Lahore Session (1929).",
                        detailHi = "लाहौर अधिवेशन (1929) के बाद 26 जनवरी 1930 को पूर्ण स्वराज दिवस मनाया गया था।",
                        highlight = "ORIGINAL TEXT",
                        subItems = listOf(
                            "Originally: 395 Articles, 22 Parts, 8 Schedules, 1 Preamble",
                            "Became Sovereign, Democratic Republic",
                            "Transformed into Provisional Parliament till 1952"
                        )
                    )
                )
            ),

            // BRANCH 9: Other Functions, Art & Super Facts
            MindMapBranch(
                id = "facts",
                title = "Other Functions, Art & Key Facts",
                titleHi = "अन्य कार्य, सुलेख एवं महत्वपूर्ण तथ्य",
                badge = "SUPER FACTS",
                colorKey = "teal",
                nodes = listOf(
                    MindMapItem(
                        label = "Non-Constitution Functions",
                        detail = "Ratified Commonwealth, adopted Flag, Anthem, Song & elected President.",
                        detailHi = "संविधान निर्माण के अलावा अन्य ऐतिहासिक निर्णय।",
                        highlight = "DATES",
                        subItems = listOf(
                            "National Flag adopted: 22 July 1947 (moved by Nehru; designed by Pingali Venkayya, approved 1921 Vijayawada)",
                            "Commonwealth membership ratified: May 1949",
                            "National Anthem ('Jana Gana Mana' by Rabindranath Tagore): 24 Jan 1950",
                            "National Song ('Vande Mataram' by Bankim Chandra Chatterjee): 24 Jan 1950",
                            "1st President Dr. Rajendra Prasad elected: 24/26 Jan 1950"
                        )
                    ),
                    MindMapItem(
                        label = "Calligraphy, Decoration & Symbol",
                        detail = "Largest written Constitution in the world.",
                        detailHi = "विश्व का सबसे बड़ा लिखित संविधान।",
                        highlight = "ART",
                        subItems = listOf(
                            "English Calligrapher: Prem Bihari Narain Raizada",
                            "Hindi Calligrapher: Vasant Krishan Vaidya",
                            "Decorated by: Nand Lal Bose & Beohar Rammanohar Sinha",
                            "Symbol of Constituent Assembly: Elephant",
                            "Original Language: English | Discussions compiled in: 12 Volumes"
                        )
                    ),
                    MindMapItem(
                        label = "Important Female Members (Total: 15)",
                        detail = "Key women members highlighted in lecture & PYQs:",
                        detailHi = "कुल 15 महिला सदस्य:",
                        highlight = "15 WOMEN",
                        subItems = listOf(
                            "Rajkumari Amrit Kaur → 1st Health Minister of India",
                            "Sucheta Kripalani → 1st Female CM of Uttar Pradesh",
                            "Sarojini Naidu → 1st Governor of Uttar Pradesh",
                            "Ammu Swaminathan → Elected from Madras Constituency (1946)"
                        )
                    ),
                    MindMapItem(
                        label = "Famous Quotes, Books & Extra Facts",
                        detail = "Direct one-liner questions from SSC exams:",
                        detailHi = "कथन, पुस्तकें और अतिरिक्त तथ्य:",
                        highlight = "ONE-LINERS",
                        subItems = listOf(
                            "Mahatma Gandhi was NOT a member of the Constituent Assembly",
                            "15 Aug 1947 midnight: Nehru hoisted flag above Lahori Gate (Red Fort); Sarvepalli Radhakrishnan spoke after Nehru",
                            "Socialist Party demanded dissolution & re-election by adult suffrage",
                            "Ambedkar (26 Jan 1950): 'Life of contradictions' — political equality vs social/economic inequality",
                            "Ambedkar called Article 32 (Right to Constitutional Remedies) 'Soul of the Constitution'",
                            "Somnath Lahiri (Samyobad / Swadhinata): Called CA 'conspiracy of Britishers'",
                            "H. M. Seervai authored 'Constitutional Law of India'",
                            "India according to Constitution: 'Union of States' (Art. 1)"
                        )
                    )
                )
            )
        ),

        // ---------------- CRAM CARDS (RAT JAO) ----------------
        cramCards = listOf(
            CramFact("c1", "Basics", "Which country started the tradition of a written Constitution & when?", "USA — 1787 (Independence: 4 July 1776)", "USA — 1787 (स्वतंत्रता: 4 जुलाई 1776)", "U-1787"),
            CramFact("c2", "Timeline", "Who chaired the 1928 Nehru Report at Lucknow?", "Motilal Nehru", "मोतीलाल नेहरू", "Father (1928) = Draft, Son (1938) = Adult franchise"),
            CramFact("c3", "Timeline", "Who FIRST proposed the idea of a Constituent Assembly (1934)?", "M. N. Roy", "एम. एन. रॉय", "R for Roy = 1st Idea (1934)"),
            CramFact("c4", "Timeline", "When did INC officially demand a Constituent Assembly?", "1935", "1935", "1934 Roy → 1935 INC → 1938 Nehru"),
            CramFact("c5", "Timeline", "Which Viceroy made the August Offer (1940)?", "Lord Linlithgow", "लॉर्ड लिनलिथगो", "Aug 40 = Linlithgow"),
            CramFact("c6", "Timeline", "Year of Cripps Proposal & Wavell Plan?", "Cripps: 1942 | Wavell: 1945", "क्रिप्स: 1942 | वेवेल: 1945", "40 Aug, 42 Cripps, 45 Wavell, 46 Cabinet"),
            CramFact("c7", "Cabinet Mission", "Name the 3 members of Cabinet Mission Plan (1946).", "Pethick-Lawrence (Chairman), Stafford Cripps, A. V. Alexander", "पेथिक लॉरेंस (अध्यक्ष), स्टैफोर्ड क्रिप्स, ए.वी. अलेक्जेंडर", "Trick: P-C-A (Pethick, Cripps, Alexander)"),
            CramFact("c8", "Seats", "Total seats in Constituent Assembly before partition?", "389 (296 Elected + 93 Nominated)", "389 (296 निर्वाचित + 93 मनोनीत)", "292 Gov + 4 Chief Comm + 93 Princely = 389"),
            CramFact("c9", "Seats", "Ratio of population per seat in Constituent Assembly?", "1 seat per 1 million (10 lakh)", "प्रति 10 लाख जनसंख्या पर 1 सीट"),
            CramFact("c10", "Seats", "Remaining seats after Muslim League boycott / partition?", "299 seats", "299 सीटें", "389 → 299"),
            CramFact("c11", "Seats", "Which province had highest seats on 31 Dec 1947?", "United Provinces (UP)", "संयुक्त प्रांत"),
            CramFact("c12", "Seats", "Which Section of Indian Independence Act 1947 recognized CA?", "Section 8(1)", "धारा 8(1)"),
            CramFact("c13", "Seats", "How many princely states were integrated after independence?", "562 princely states", "562 रियासतें"),
            CramFact("c14", "Interim Govt", "When was Interim Govt announced & formed?", "Announced: 24 Aug 1946 | Formed: 2 Sep 1946", "घोषणा: 24 अगस्त 1946 | गठन: 2 सितंबर 1946"),
            CramFact("c15", "Interim Govt", "Defence Minister in Interim Government (1946)?", "Baldev Singh (INC)", "बलदेव सिंह (कांग्रेस)", "Bal (Strength) = Defence"),
            CramFact("c16", "Interim Govt", "Finance Minister in Interim Government (1946)?", "Liaquat Ali Khan (ML — 1st PM of Pakistan)", "लियाकत अली खान (मुस्लिम लीग)"),
            CramFact("c17", "Interim Govt", "Law Minister in Interim Govt (1946) vs 1st Law Minister (1947)?", "1946: Jogendra Nath Mandal (ML) | 1947: Dr. B. R. Ambedkar", "1946: जोगेंद्र नाथ मंडल | 1947: बी.आर. अंबेडकर"),
            CramFact("c18", "Interim Govt", "Railways & Post / Labour / Industries in Interim Govt?", "Railways: Abdur Rab Nishtar | Labour: Jagjivan Ram | Industries: John Mathai", "रेल: अब्दुर रब निश्तर | श्रम: जगजीवन राम | उद्योग: जॉन मथाई"),
            CramFact("c19", "Working", "Date & attendance of 1st meeting of CA?", "9 Dec 1946 (211 members present)", "9 दिसंबर 1946 (211 सदस्य उपस्थित)"),
            CramFact("c20", "Working", "Temporary President vs Permanent President of CA?", "Temporary: Dr. Sachchidananda Sinha | Permanent: Dr. Rajendra Prasad", "अस्थायी: सच्चिदानंद सिन्हा | स्थायी: डॉ. राजेंद्र प्रसाद"),
            CramFact("c21", "Working", "Chair when CA met as Legislative Body?", "G. V. Mavalankar", "जी. वी. मावलंकर", "Constituent = Prasad, Legislative = Mavalankar"),
            CramFact("c22", "Working", "Two Vice Presidents of Constituent Assembly?", "H. C. Mukherjee & V. T. Krishnamachari", "एच.सी. मुखर्जी एवं वी.टी. कृष्णामाचारी"),
            CramFact("c23", "Working", "Constitutional Advisor vs Secretary vs Chief Draftsman?", "Advisor: B. N. Rau | Secretary: H. V. R. Iyengar | Draftsman: S. N. Mukherjee", "सलाहकार: बी.एन. राव | सचिव: एच.वी.आर. अयंगर | प्रारूपकार: एस.एन. मुखर्जी"),
            CramFact("c24", "Working", "Objective Resolution moved & adopted dates?", "Moved: 13 Dec 1946 (Nehru) | Adopted: 22 Jan 1947", "प्रस्तुत: 13 दिसंबर 1946 | अंगीकृत: 22 जनवरी 1947"),
            CramFact("c25", "Committees", "Total Major & Minor Committees of CA?", "8 Major + 13 Minor Committees", "8 प्रमुख + 13 लघु समितियाँ"),
            CramFact("c26", "Committees", "Chairman of FR Sub-Committee & Minorities Sub-Committee?", "FR: J. B. Kripalani | Minorities: H. C. Mukherjee", "मौलिक अधिकार: जे.बी. कृपलानी | अल्पसंख्यक: एच.सी. मुखर्जी"),
            CramFact("c27", "Committees", "Chairman of Credentials & Order of Business Committees?", "Credentials: Alladi Krishnaswami Ayyar | Order of Business: K. M. Munshi", "क्रेडेंशियल्स: अल्लादी कृष्णास्वामी अय्यर | कार्य क्रम: के.एम. मुंशी"),
            CramFact("c28", "Drafting", "Drafting Committee set up date, members & sitting days?", "29 Aug 1947 | 7 members | 141 days (1st meeting: 30 Aug 1947)", "29 अगस्त 1947 | 7 सदस्य | 141 दिन"),
            CramFact("c29", "Drafting", "Two replacements in Drafting Committee?", "N. Madhava Rao replaced B. L. Mitter (resigned) | T. T. Krishnamachari replaced D. P. Khaitan (died)", "बी.एल. मित्तर → एन. माधव राव | डी.पी. खैतान → टी.टी. कृष्णामाचारी"),
            CramFact("c30", "Drafting", "Dates of 3 Drafts of Indian Constitution?", "1st: 21 Feb 1948 | 2nd: 21 Oct 1948 | Final: 4 Nov 1948", "पहला: 21 Feb 1948 | दूसरा: 21 Oct 1948 | अंतिम: 4 Nov 1948"),
            CramFact("c31", "Sessions", "Total sessions, sitting days, time taken & budget?", "11 sessions | 165 days | 2 yrs 11 mos 18 days | ₹64 lakhs", "11 सत्र | 165 दिन | 2 वर्ष 11 माह 18 दिन | ₹64 लाख"),
            CramFact("c32", "Sessions", "Members who signed on 24 Jan 1950?", "284 members (including 15 women)", "284 सदस्य (15 महिलाओं सहित)"),
            CramFact("c33", "Adoption", "Provisions enforced on 26 Nov 1949 itself?", "Citizenship (Art 5–9), Elections (Art 324–329), Provisional Parliament", "नागरिकता (5–9), चुनाव (324–329), अंतरिम संसद"),
            CramFact("c34", "Adoption", "Original structure of Constitution (1949/1950)?", "395 Articles, 22 Parts, 8 Schedules, 1 Preamble", "395 अनुच्छेद, 22 भाग, 8 अनुसूचियाँ, 1 प्रस्तावना"),
            CramFact("c35", "Facts", "National Flag adopted date & designer?", "Adopted: 22 July 1947 | Designer: Pingali Venkayya (1921 Vijayawada)", "स्वीकृति: 22 जुलाई 1947 | डिज़ाइनर: पिंगली वेंकैया"),
            CramFact("c36", "Facts", "National Anthem, National Song & Commonwealth dates?", "Commonwealth: May 1949 | Anthem & Song: 24 Jan 1950", "राष्ट्रमंडल: मई 1949 | राष्ट्रगान व गीत: 24 जनवरी 1950"),
            CramFact("c37", "Facts", "English & Hindi calligraphers of original Constitution?", "English: Prem Bihari Narain Raizada | Hindi: Vasant Krishan Vaidya", "अंग्रेजी: प्रेम बिहारी नारायण रायज़ादा | हिंदी: वसंत कृष्ण वैद्य"),
            CramFact("c38", "Facts", "Who decorated the original Constitution?", "Nand Lal Bose & Beohar Rammanohar Sinha", "नंद लाल बोस एवं ब्योहार राममनोहर सिन्हा"),
            CramFact("c39", "Facts", "Symbol of Constituent Assembly & volume count of debates?", "Symbol: Elephant | Debates: 12 Volumes", "प्रतीक: हाथी | चर्चाएँ: 12 खंड"),
            CramFact("c40", "Facts", "Key women members: Amrit Kaur, Sucheta Kripalani, Sarojini Naidu?", "Amrit Kaur: 1st Health Min | Sucheta: 1st Woman CM (UP) | Sarojini: 1st Governor (UP)", "अमृत कौर: प्रथम स्वास्थ्य मंत्री | सुचेता: प्रथम महिला सीएम | सरोजिनी: प्रथम राज्यपाल"),
            CramFact("c41", "Facts", "Which famous leader was NOT a member of CA?", "Mahatma Gandhi", "महात्मा गांधी"),
            CramFact("c42", "Facts", "Author of 'Constitutional Law of India' & 'Samyobad' quote?", "H. M. Seervai (book) | Somnath Lahiri ('British conspiracy')", "एच.एम. सीरवाई | सोमनाथ लाहिड़ी ('अंग्रेजों की साजिश')")
        ),

        // ---------------- ALL 58 PDF PYQs + 17 EXTRA = 75 MCQs ----------------
        mcqs = listOf(
            GkMcq(1, "Timeline", "In which year did the Cripps Mission offer Dominion Status to India?", listOf("1942", "1934", "1939", "1945"), 0, "Cripps Proposal arrived in 1942 during World War II offering Dominion Status, which INC rejected."),
            GkMcq(2, "Timeline", "In which year was Sir Richard Stafford Cripps sent to India to win the cooperation of Indian political groups?", listOf("1909", "1917", "1942", "1929"), 2, "Stafford Cripps was sent to India in 1942 (Cripps Mission)."),
            GkMcq(3, "Timeline", "Which Viceroy of India made the declaration known as the 'August Offer'?", listOf("Lord Chelmsford", "Lord Linlithgow", "Lord Willingdon", "Lord Reading"), 1, "Lord Linlithgow announced the August Offer in August 1940."),
            GkMcq(4, "Timeline", "In which year did Motilal Nehru chair the committee to prepare the early draft (Nehru Report) of the Constitution?", listOf("1944", "1928", "1934", "1939"), 1, "The Nehru Report was submitted in 1928 at the All Parties Conference in Lucknow chaired by Motilal Nehru."),
            GkMcq(5, "Seats", "How many members initially constituted the Indian Constituent Assembly before membership reduced after partition?", listOf("389", "390", "391", "392"), 0, "Under the Cabinet Mission Plan (1946), total seats were 389 (296 elected + 93 nominated)."),
            GkMcq(6, "Key Facts", "Who among the following was NOT a member of the Constituent Assembly?", listOf("Dr. B.R. Ambedkar", "Sardar Vallabhbhai Patel", "Mahatma Gandhi", "Jawaharlal Nehru"), 2, "Mahatma Gandhi chose not to join the Constituent Assembly."),
            GkMcq(7, "Timeline", "'The Constitution of free India must be framed, without outside interference, by a constituent assembly elected on the basis of adult franchise.' Who made this statement (1938)?", listOf("M. N. Roy", "Jawaharlal Nehru", "Sardar Patel", "Mahatma Gandhi"), 1, "Jawaharlal Nehru made this declaration on behalf of INC in 1938."),
            GkMcq(8, "Committees", "Gopinath Bordoloi, who chaired the NE Frontier Tribal Areas & Assam Excluded Areas Sub-Committee, belonged to which state?", listOf("Gujarat", "Assam", "Kerala", "Andhra Pradesh"), 1, "Gopinath Bordoloi was from Assam."),
            GkMcq(9, "Seats", "How many women representatives did the Constituent Assembly have?", listOf("18", "13", "11", "15"), 3, "There were 15 women members in the Constituent Assembly."),
            GkMcq(10, "Seats", "Which province had the highest membership in the Constituent Assembly of India as on 31 December 1947?", listOf("East Punjab", "Madras", "United Provinces", "Bombay"), 2, "United Provinces (now Uttar Pradesh) had the highest representation in the Constituent Assembly."),
            GkMcq(11, "Seats", "How many members represented the Indian Princely States in the Constituent Assembly in 1946?", listOf("81", "93", "75", "62"), 1, "93 seats were allotted to Princely States (nominated by rulers)."),
            GkMcq(12, "Seats", "How many independent princely states were integrated into India after independence?", listOf("535", "575", "545", "562"), 3, "562 princely states were integrated into India."),
            GkMcq(13, "Key Facts", "Which of the following was NOT a real condition during the unrest when India's Constitution was being drafted?", listOf("The socio-economic condition of the people was very favorable", "Princely states were uncertain about their future", "The country had many different communities", "Partition of India and Pakistan was confirmed"), 0, "Socio-economic conditions were extremely challenging, not favorable, at independence."),
            GkMcq(14, "Seats", "As of December 1947 (post-partition), the Constituent Assembly had ______ members.", listOf("230", "275", "245", "299"), 3, "After Muslim League boycott and partition, 299 members remained."),
            GkMcq(15, "Seats", "The Constituent Assembly was recognised by Section ______ of the Indian Independence Act, 1947.", listOf("6(2)", "10(1)", "12(2)", "8(1)"), 3, "Section 8(1) of the Indian Independence Act, 1947 recognized the Constituent Assembly."),
            GkMcq(16, "Key Facts", "Who among the following became a member of the Constituent Assembly from Madras Constituency in 1946?", listOf("Ammu Swaminathan", "Kamla Chaudhry", "Hansa Jivraj Mehta", "Begum Aizaz Rasul"), 0, "Ammu Swaminathan was elected from the Madras Constituency in 1946."),
            GkMcq(17, "Drafting", "Who among the following is called the 'Father of the Indian Constitution'?", listOf("Bhim Rao Ambedkar", "P. Subbarayan", "Gopinath Bordoloi", "Rajendra Prasad"), 0, "Dr. B. R. Ambedkar is known as the Father & Chief Architect of the Indian Constitution."),
            GkMcq(18, "Working", "Who was the Constitutional Advisor to the Constituent Assembly?", listOf("B. N. Rau", "Alladi Krishnaswami Ayyar", "T. T. Krishnamachari", "K. M. Munshi"), 0, "Sir B. N. Rau served as the Constitutional Advisor."),
            GkMcq(19, "Working", "Who was the first and temporary President of the Constituent Assembly?", listOf("B. N. Rau", "B. R. Ambedkar", "Dr. Sachchidananda Sinha", "H. V. R. Iyengar"), 2, "Dr. Sachchidananda Sinha presided temporarily on 9 December 1946 before Dr. Rajendra Prasad was elected."),
            GkMcq(20, "Working", "Who was elected permanent President of the Constituent Assembly in 1946?", listOf("B. R. Ambedkar", "Jawaharlal Nehru", "Rajendra Prasad", "Sardar Vallabhbhai Patel"), 2, "Dr. Rajendra Prasad was elected President of the Constituent Assembly."),
            GkMcq(21, "Working", "Who chaired the Constituent Assembly as constituent body and later became the 1st President of independent India?", listOf("Rajendra Prasad", "B. R. Ambedkar", "Jawaharlal Nehru", "Sardar Patel"), 0, "Dr. Rajendra Prasad became the first President of India on 26 January 1950."),
            GkMcq(22, "Key Facts", "Who hand-calligraphed the English version of the original Indian Constitution?", listOf("B. N. Rau", "Prem Behari Narain Raizada", "S. N. Mukherjee", "Gopalaswami Ayyangar"), 1, "Prem Behari Narain Raizada calligraphed the original English manuscript."),
            GkMcq(23, "Interim Govt", "Who was appointed as the first Law Minister of Independent India in 1947?", listOf("Dr. B. R. Ambedkar", "Lokmanya Tilak", "Sardar Vallabhbhai Patel", "Lal Bahadur Shastri"), 0, "Dr. B. R. Ambedkar became India's first Law Minister in 1947 (while Jogendra Nath Mandal held Law in the 1946 Interim Govt)."),
            GkMcq(24, "Working", "Who among the following was the Secretary of the Constituent Assembly?", listOf("Hussain Imam", "Dr. Rajendra Prasad", "H. V. R. Iyengar", "H. C. Mookherjee"), 2, "H. V. R. Iyengar was the Secretary of the Constituent Assembly."),
            GkMcq(25, "Interim Govt", "Who was appointed as the Defence Minister in the Interim Government of 1946?", listOf("C. Rajagopalachari", "Baldev Singh", "Vallabhbhai Patel", "Asaf Ali"), 1, "Baldev Singh (INC) held the Defence portfolio in the 1946 Interim Government."),
            GkMcq(26, "Key Facts", "Who wrote the Hindi version of the original Indian Constitution in calligraphic style?", listOf("S. N. Mukherjee", "Prem Behari Narain Raizada", "Vasant Krishan Vaidya", "Nand Lal Bose"), 2, "Vasant Krishan Vaidya calligraphed the Hindi version; Nand Lal Bose & Beohar Rammanohar Sinha decorated it."),
            GkMcq(27, "Working", "Who was the Chief Draftsman of the Constituent Assembly?", listOf("K. M. Munshi", "Vasant Krishan Vaidya", "S. N. Mukherjee", "H. V. R. Iyengar"), 2, "S. N. Mukherjee served as the Chief Draftsman of the Constitution."),
            GkMcq(28, "Committees", "Who served as the chairman of the Fundamental Rights Sub-Committee?", listOf("H. C. Mookherjee", "G. V. Mavalankar", "J. B. Kripalani", "A. V. Thakkar"), 2, "J. B. Kripalani chaired the Fundamental Rights Sub-Committee under Sardar Patel's Advisory Committee."),
            GkMcq(29, "Committees", "Who was the Chairman of the Union (Central) Constitution Committee?", listOf("Rajendra Prasad", "Jawaharlal Nehru", "Vallabhbhai Patel", "B. P. Sitaramayya"), 1, "Jawaharlal Nehru chaired Union Powers, Union Constitution, and States Committees."),
            GkMcq(30, "Committees", "Which of the following committees was NOT chaired by Dr. Rajendra Prasad?", listOf("Union Powers Committee", "Committee on Rules of Procedure", "Ad-hoc Committee on National Flag", "Finance and Staff Committee"), 0, "Union Powers Committee was chaired by Jawaharlal Nehru."),
            GkMcq(31, "Drafting", "Who is regarded as the chief architect and Chairman of the Drafting Committee?", listOf("Jawaharlal Nehru", "Dr. B. R. Ambedkar", "Rajendra Prasad", "Sardar Patel"), 1, "Dr. B. R. Ambedkar chaired the 7-member Drafting Committee."),
            GkMcq(32, "Committees", "Who chaired the Advisory Committee on Fundamental Rights, Minorities, and Tribal & Excluded Areas?", listOf("Sardar Vallabhbhai Patel", "Jawaharlal Nehru", "K. M. Munshi", "Dr. B. R. Ambedkar"), 0, "Sardar Vallabhbhai Patel headed this major Advisory Committee."),
            GkMcq(33, "Committees", "Who headed the Credentials Committee in the Constituent Assembly?", listOf("Alladi Krishnaswami Aiyar", "T. T. Krishnamachari", "Jawaharlal Nehru", "K. M. Munshi"), 0, "Alladi Krishnaswami Ayyar chaired the Credentials Committee."),
            GkMcq(34, "Committees", "Which pair is correctly matched with their committee role in the Constituent Assembly?", listOf("G. V. Mavalankar – Functions of the Constituent Assembly", "B. R. Ambedkar – Functions of the Assembly", "N. Gopalaswami Ayyangar – Order of Business", "K. M. Munshi – Fundamental Rights Committee"), 0, "G. V. Mavalankar chaired the Committee on Functions of the Constituent Assembly."),
            GkMcq(35, "Committees", "G. V. Mavalankar was the Chairman of the ______ of the Constituent Assembly of India.", listOf("Ad-hoc Committee on National Flag", "Committee on the Functions", "Advisory Committee on Fundamental Rights", "Order of Business Committee"), 1, "G. V. Mavalankar headed the Committee on the Functions of the Constituent Assembly."),
            GkMcq(36, "Committees", "Who chaired the Drafting Committee of the Constituent Assembly?", listOf("Sardar Vallabhbhai Patel", "Dr. B. R. Ambedkar", "Dr. Rajendra Prasad", "Jawaharlal Nehru"), 1, "Dr. B. R. Ambedkar was Chairman of the Drafting Committee."),
            GkMcq(37, "Sessions", "When was the fifth session of the Constituent Assembly held?", listOf("27–30 January 1948", "14–30 August 1947", "9–23 December 1946", "14–31 July 1947"), 1, "The 5th session took place from 14 to 30 August 1947."),
            GkMcq(38, "Working", "When was the Objective Resolution unanimously adopted by the Constituent Assembly?", listOf("15 August 1949", "22 January 1947", "31 August 1950", "26 January 1948"), 1, "Moved on 13 Dec 1946, unanimously adopted on 22 Jan 1947."),
            GkMcq(39, "Working", "The Objective Resolution in the Constituent Assembly was moved by:", listOf("Dr. B. R. Ambedkar", "Jawaharlal Nehru", "Dr. Rajendra Prasad", "Sardar Vallabhbhai Patel"), 1, "Jawaharlal Nehru moved the Objective Resolution on 13 Dec 1946."),
            GkMcq(40, "Adoption", "After the Constitution came into force in 1950, the Constituent Assembly transformed into the ______ till 1952.", listOf("Supreme Court of India", "Finance Commission of India", "Provisional Parliament of India", "Election Commission of India"), 2, "It functioned as India's Provisional Parliament until the first general elections in 1952."),
            GkMcq(41, "Working", "On which date did the Constituent Assembly hold its first meeting?", listOf("15 December 1947", "15 August 1947", "9 December 1946", "9 December 1947"), 2, "The first meeting was held on 9 December 1946 with 211 members present."),
            GkMcq(42, "Sessions", "Across 11 sessions, how many total sitting days did the Constituent Assembly take to frame the Constitution?", listOf("180", "165", "115", "132"), 1, "The Constituent Assembly held 11 sessions spread over 165 days."),
            GkMcq(43, "Key Facts", "Who moved the resolution proposing the horizontal tricolour National Flag of India?", listOf("Sardar Vallabhbhai Patel", "Jawaharlal Nehru", "Mahatma Gandhi", "Dr. Rajendra Prasad"), 1, "Jawaharlal Nehru moved the National Flag resolution adopted on 22 July 1947."),
            GkMcq(44, "Sessions", "How much total time was taken to frame the Constitution of India?", listOf("3 years, 6 months, 23 days", "2 years, 11 months, 18 days", "4 years, 3 months, 29 days", "1 year, 10 months, 15 days"), 1, "Exactly 2 years, 11 months, and 18 days."),
            GkMcq(45, "Adoption", "The Constitution of India was ADOPTED on:", listOf("15th August 1947", "26th November 1949", "9th December 1946", "26th January 1950"), 1, "Adopted on 26 November 1949; fully enforced on 26 January 1950."),
            GkMcq(46, "Adoption", "When is Constitution Day (Samvidhan Diwas) observed in India?", listOf("12 January", "26 November", "26 January", "31 October"), 1, "26 November is celebrated as Constitution Day because the Constitution was adopted on 26 Nov 1949."),
            GkMcq(47, "Adoption", "Republic Day in India commemorates:", listOf("India's independence", "Formation of Constituent Assembly", "The date when the Constitution came into effect", "First meeting of Constituent Assembly"), 2, "26 January 1950 is when the Constitution came fully into effect."),
            GkMcq(48, "Adoption", "On what date was the Constitution of India put into full force?", listOf("15 August 1947", "26 January 1950", "26 November 1949", "30 January 1950"), 1, "26 January 1950 was chosen to honour Purna Swaraj Day (26 Jan 1930)."),
            GkMcq(49, "Adoption", "The original Constitution contained 395 Articles divided into ______ Parts.", listOf("22", "19", "21", "24"), 0, "Originally 395 Articles, 22 Parts, 8 Schedules, and 1 Preamble."),
            GkMcq(50, "Adoption", "When adopted on 26 Nov 1949, how many Articles and Schedules did the original Constitution contain?", listOf("284 Articles & 8 Schedules", "395 Articles & 12 Schedules", "395 Articles & 8 Schedules", "444 Articles & 12 Schedules"), 2, "395 Articles and 8 Schedules originally (284 was the number of members who signed on 24 Jan 1950!)."),
            GkMcq(51, "Adoption", "When did India declare itself a Sovereign, Democratic Republic?", listOf("14 November 1929", "2 October 1949", "15 August 1947", "26 January 1950"), 3, "India became a Sovereign, Democratic Republic on 26 January 1950."),
            GkMcq(52, "Key Facts", "On 15 August 1947, Jawaharlal Nehru hoisted the National Flag above the ______ of Red Fort in Delhi.", listOf("Delhi Gate", "Kashmiri Gate", "Ajmeri Gate", "Lahori Gate"), 3, "PM Nehru hoisted the tricolour above the Lahori Gate of Red Fort."),
            GkMcq(53, "Adoption", "In which year did the Constituent Assembly adopt the National Anthem ('Jana Gana Mana')?", listOf("1950", "1947", "1952", "1949"), 0, "Adopted on 24 January 1950 along with the National Song ('Vande Mataram')."),
            GkMcq(54, "Key Facts", "Who termed the Right to Constitutional Remedies (Art. 32) the 'soul of the Constitution'?", listOf("Vallabhbhai Patel", "B. R. Ambedkar", "Jawaharlal Nehru", "Rajendra Prasad"), 1, "Dr. B. R. Ambedkar called Article 32 the heart and soul of the Constitution."),
            GkMcq(55, "Key Facts", "According to the Constitution of India, India is a ______.", listOf("Commonwealth of States", "Union of States", "Federation of States", "Confederation of States"), 1, "Article 1 describes India as a 'Union of States'."),
            GkMcq(56, "Basics", "Which type of system did the leaders of independent India decide to adopt?", listOf("Promote welfare of all rather than a few", "Promote welfare of the government", "Promote welfare of private enterprises", "Promote welfare of few rather than all"), 0, "India adopted a welfare-oriented democratic system for all citizens."),
            GkMcq(57, "Basics", "Which of the following is NOT a political philosophy of the Indian Constitution?", listOf("Sensitive for historically disadvantaged groups", "Open to community values", "Sensitive to religious & linguistic minorities", "Non-committal to building a common national identity"), 3, "The Constitution actively commits to building a common national identity."),
            GkMcq(58, "Adoption", "Which statement regarding the Constituent Assembly is CORRECT?", listOf("Adopted National Anthem in January 1950", "Adopted National Song in January 1948", "Adopted National Flag in July 1949", "Ratified Commonwealth membership in May 1947"), 0, "Anthem & Song: 24 Jan 1950 | Flag: 22 Jul 1947 | Commonwealth: May 1949."),

            // ---- EXTRA HIGH-YIELD MCQs COVERING EVERY REMAINING PDF FACT ----
            GkMcq(59, "Basics", "In which year did the USA establish the tradition of a written Constitution?", listOf("1776", "1787", "1789", "1791"), 1, "USA adopted its Constitution in 1787 (Independence was 4 July 1776)."),
            GkMcq(60, "Timeline", "Who FIRST proposed the idea of a Constituent Assembly for India in 1934?", listOf("M. N. Roy", "Motilal Nehru", "Jawaharlal Nehru", "B. R. Ambedkar"), 0, "M. N. Roy first proposed the idea in 1934; INC officially demanded it in 1935."),
            GkMcq(61, "Timeline", "Who was the Chairman of the 3-member Cabinet Mission Plan (1946)?", listOf("Stafford Cripps", "A. V. Alexander", "Pethick-Lawrence", "Lord Wavell"), 2, "Pethick-Lawrence chaired the Cabinet Mission Plan alongside Cripps and A. V. Alexander."),
            GkMcq(62, "Seats", "Out of 296 British India seats, how many came from Chief Commissioners' Provinces?", listOf("4", "11", "93", "292"), 0, "292 came from 11 Governor's Provinces + 4 from Chief Commissioner's Provinces = 296."),
            GkMcq(63, "Seats", "One seat in the Constituent Assembly was allotted per ______ population.", listOf("1 lakh", "5 lakh", "1 million (10 lakh)", "2 million"), 2, "1 seat per 1 million population, divided among Muslims, Sikhs, and General."),
            GkMcq(64, "Interim Govt", "Who held the Finance portfolio in the Interim Government of 1946?", listOf("John Mathai", "Liaquat Ali Khan", "C. Rajagopalachari", "Sardar Patel"), 1, "Liaquat Ali Khan (Muslim League, later 1st PM of Pakistan) was Finance Minister."),
            GkMcq(65, "Interim Govt", "Who held the Law portfolio in the 1946 Interim Government?", listOf("Dr. B. R. Ambedkar", "Jogendra Nath Mandal", "Jagjivan Ram", "Abdur Rab Nishtar"), 1, "Jogendra Nath Mandal (ML) held Law in 1946; Dr. Ambedkar became Law Minister in 1947."),
            GkMcq(66, "Interim Govt", "Who was the Commander-in-Chief during the 1946 Interim Government?", listOf("Lord Mountbatten", "Viscount Wavell", "Sir Claude Auchinleck", "Stafford Cripps"), 2, "Sir Claude Auchinleck was the Commander-in-Chief."),
            GkMcq(67, "Working", "Who were the two Vice Presidents of the Constituent Assembly?", listOf("H. C. Mukherjee & V. T. Krishnamachari", "B. N. Rau & S. N. Mukherjee", "G. V. Mavalankar & K. M. Munshi", "J. B. Kripalani & A. V. Thakkar"), 0, "Both H. C. Mukherjee and V. T. Krishnamachari served as Vice Presidents."),
            GkMcq(68, "Working", "How many members attended the 1st meeting of the Constituent Assembly on 9 Dec 1946?", listOf("284", "211", "299", "389"), 1, "211 members attended Day 1 (9 Dec 1946); 284 signed on 24 Jan 1950."),
            GkMcq(69, "Committees", "Who replaced B. L. Mitter in the Drafting Committee after he resigned?", listOf("T. T. Krishnamachari", "N. Madhava Rao", "K. M. Munshi", "Muhammad Saadullah"), 1, "N. Madhava Rao replaced B. L. Mitter (resigned), while T. T. Krishnamachari replaced D. P. Khaitan (died)."),
            GkMcq(70, "Drafting", "When was the Drafting Committee set up and for how many days did it sit?", listOf("29 Aug 1947 • 141 days", "13 Dec 1946 • 165 days", "22 Jul 1947 • 120 days", "4 Nov 1948 • 100 days"), 0, "Set up on 29 Aug 1947; 1st meeting 30 Aug 1947; sat for 141 days."),
            GkMcq(71, "Drafting", "When was the 1st Draft of the Indian Constitution published for public discussion?", listOf("21 Feb 1948", "21 Oct 1948", "4 Nov 1948", "26 Nov 1949"), 0, "1st Draft: 21 Feb 1948 (8 months discussion) | 2nd: 21 Oct 1948 | Final: 4 Nov 1948."),
            GkMcq(72, "Sessions", "What was the approximate total budget spent to frame the Indian Constitution?", listOf("₹32 lakhs", "₹64 lakhs", "₹96 lakhs", "₹1.2 crore"), 1, "Total expenditure was ₹64 lakhs across 11 sessions and 165 days."),
            GkMcq(73, "Sessions", "How many members signed the Constitution on 24 January 1950?", listOf("211", "284 (including 15 women)", "299", "389"), 1, "284 members including 15 women signed the Constitution on 24 Jan 1950."),
            GkMcq(74, "Key Facts", "Who designed the Indian National Flag (approved by Gandhi at Vijayawada, 1921)?", listOf("Bankim Chandra Chatterjee", "Pingali Venkayya", "Nand Lal Bose", "Rabindranath Tagore"), 1, "Pingali Venkayya designed the Indian National Flag."),
            GkMcq(75, "Key Facts", "What was the official symbol of the Constituent Assembly & how many volumes contain its printed debates?", listOf("Lion • 10 Volumes", "Elephant • 12 Volumes", "Lotus • 8 Volumes", "Ashoka Chakra • 14 Volumes"), 1, "The Elephant was the symbol/seal, and debates were compiled into 12 volumes.")
        )
    )
}
