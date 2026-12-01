package com.example.core

import com.example.data.model.ContentItem
import com.example.data.model.CurriculumSubject
import com.example.data.model.Exam

data class SpecializationDef(
    val id: String,
    val nameEn: String,
    val nameAr: String
)

data class TrackDef(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val specializations: List<SpecializationDef>
)

object CurriculumCatalog {

    val tracks: List<TrackDef> = listOf(
        TrackDef(
            id = "medicine",
            nameEn = "Medicine & Life Sciences",
            nameAr = "الطب وعلوم الحياة",
            descriptionEn = "Core subjects plus Physics or Mathematics",
            descriptionAr = "المواد الأساسية مع الفيزياء أو الرياضيات",
            specializations = listOf(
                SpecializationDef("physics", "Physics", "الفيزياء"),
                SpecializationDef("mathematics", "Mathematics", "الرياضيات")
            )
        ),
        TrackDef(
            id = "engineering",
            nameEn = "Engineering & Computer Science",
            nameAr = "الهندسة وعلوم الحاسب",
            descriptionEn = "Core subjects plus Chemistry or Programming",
            descriptionAr = "المواد الأساسية مع الكيمياء أو البرمجة",
            specializations = listOf(
                SpecializationDef("chemistry", "Chemistry", "الكيمياء"),
                SpecializationDef("programming", "Programming", "البرمجة")
            )
        ),
        TrackDef(
            id = "business",
            nameEn = "Business",
            nameAr = "الأعمال",
            descriptionEn = "Core subjects plus Accounting or Business Administration",
            descriptionAr = "المواد الأساسية مع المحاسبة أو إدارة الأعمال",
            specializations = listOf(
                SpecializationDef("accounting", "Accounting", "المحاسبة"),
                SpecializationDef("business_admin", "Business Administration", "إدارة الأعمال")
            )
        ),
        TrackDef(
            id = "arts",
            nameEn = "Arts & Humanities",
            nameAr = "الآداب والعلوم الإنسانية",
            descriptionEn = "Core subjects plus Psychology or Second Language (French/German)",
            descriptionAr = "المواد الأساسية مع علم النفس أو اللغة الثانية (فرنسي/ألماني)",
            specializations = listOf(
                SpecializationDef("psychology", "Psychology", "علم النفس"),
                SpecializationDef("french", "French (2nd Language)", "اللغة الفرنسية"),
                SpecializationDef("german", "German (2nd Language)", "اللغة الألمانية")
            )
        )
    )

    val egyptianGovernorates: List<Pair<String, String>> = listOf(
        "Cairo" to "القاهرة",
        "Giza" to "الجيزة",
        "Alexandria" to "الإسكندرية",
        "Dakahlia" to "الدقهلية",
        "Sharqia" to "الشرقية",
        "Qalyubia" to "القليوبية",
        "Gharbia" to "الغربية",
        "Monufia" to "المنوفية",
        "Beheira" to "البحيرة",
        "Kafr El Sheikh" to "كفر الشيخ",
        "Damietta" to "دمياط",
        "Port Said" to "بورسعيد",
        "Ismailia" to "الإسماعيلية",
        "Suez" to "السويس",
        "Faiyum" to "الفيوم",
        "Beni Suef" to "بني سويف",
        "Minya" to "المنيا",
        "Asyut" to "أسيوط",
        "Sohag" to "سوهاج",
        "Qena" to "قنا",
        "Luxor" to "الأقصر",
        "Aswan" to "أسوان",
        "Red Sea" to "البحر الأحمر",
        "Matrouh" to "مطروح",
        "North Sinai" to "شمال سيناء",
        "South Sinai" to "جنوب سيناء",
        "New Valley" to "الوادي الجديد"
    )

    fun trackName(trackId: String, isArabic: Boolean): String {
        val t = tracks.firstOrNull { it.id == trackId } ?: return trackId
        return if (isArabic) t.nameAr else t.nameEn
    }

    fun specializationName(specId: String, isArabic: Boolean): String {
        val s = tracks.flatMap { it.specializations }.firstOrNull { it.id == specId } ?: return specId
        return if (isArabic) s.nameAr else s.nameEn
    }

    val defaultSubjects: List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "arabic",
            nameEn = "Arabic Language",
            nameAr = "اللغة العربية",
            trackIds = listOf("medicine", "engineering", "business", "arts"),
            specializationIds = emptyList(),
            sharedCore = true,
            units = listOf("النحو والصرف - المشتقات", "الأدب والبلاغة الحديثة", "القراءة المتحررة والنصوص"),
            active = true
        ),
        CurriculumSubject(
            id = "english",
            nameEn = "English Language",
            nameAr = "اللغة الإنجليزية",
            trackIds = listOf("medicine", "engineering", "business", "arts"),
            specializationIds = emptyList(),
            sharedCore = true,
            units = listOf("Unit 1: Academic Innovation", "Unit 2: Future Modal Structures", "Unit 3: Critical Reading & Essay"),
            active = true
        ),
        CurriculumSubject(
            id = "history",
            nameEn = "History",
            nameAr = "التاريخ",
            trackIds = listOf("medicine", "engineering", "business", "arts"),
            specializationIds = emptyList(),
            sharedCore = true,
            units = listOf("الفصل الأول: الحضارة المصرية والإسلامية", "الفصل الثاني: الفتوحات والتوسع الحضاري", "الفصل الثالث: مصر في العصر الحديث"),
            active = true
        ),
        CurriculumSubject(
            id = "physics",
            nameEn = "Physics",
            nameAr = "الفيزياء",
            trackIds = listOf("medicine"),
            specializationIds = listOf("physics"),
            sharedCore = false,
            units = listOf("Wave Motion & Sound", "Optics & Refraction", "Fluid Mechanics"),
            active = true
        ),
        CurriculumSubject(
            id = "mathematics",
            nameEn = "Mathematics",
            nameAr = "الرياضيات",
            trackIds = listOf("medicine"),
            specializationIds = listOf("mathematics"),
            sharedCore = false,
            units = listOf("Calculus: Limits & Continuity", "Trigonometric Identities", "Algebra & Logarithms"),
            active = true
        ),
        CurriculumSubject(
            id = "chemistry",
            nameEn = "Chemistry",
            nameAr = "الكيمياء",
            trackIds = listOf("engineering"),
            specializationIds = listOf("chemistry"),
            sharedCore = false,
            units = listOf("Atomic Structure & Quantum Numbers", "Modern Periodic Table", "Chemical Bonding"),
            active = true
        ),
        CurriculumSubject(
            id = "programming",
            nameEn = "Programming & CS",
            nameAr = "البرمجة وعلوم الحاسب",
            trackIds = listOf("engineering"),
            specializationIds = listOf("programming"),
            sharedCore = false,
            units = listOf("Algorithms & Complexity", "Object-Oriented Design", "Data Structures & Graphs"),
            active = true
        ),
        CurriculumSubject(
            id = "accounting",
            nameEn = "Accounting",
            nameAr = "المحاسبة",
            trackIds = listOf("business"),
            specializationIds = listOf("accounting"),
            sharedCore = false,
            units = listOf("Financial Statements", "Partnership Accounting", "Cost Analysis"),
            active = true
        ),
        CurriculumSubject(
            id = "business_admin",
            nameEn = "Business Administration",
            nameAr = "إدارة الأعمال",
            trackIds = listOf("business"),
            specializationIds = listOf("business_admin"),
            sharedCore = false,
            units = listOf("Strategic Management", "Organizational Behavior", "Digital Marketing"),
            active = true
        ),
        CurriculumSubject(
            id = "psychology",
            nameEn = "Psychology",
            nameAr = "علم النفس",
            trackIds = listOf("arts"),
            specializationIds = listOf("psychology"),
            sharedCore = false,
            units = listOf("Cognitive Processes", "Motivation & Emotion", "Social Psychology"),
            active = true
        ),
        CurriculumSubject(
            id = "french",
            nameEn = "French Language",
            nameAr = "اللغة الفرنسية",
            trackIds = listOf("arts"),
            specializationIds = listOf("french"),
            sharedCore = false,
            units = listOf("Unité 1: Le Club des Citadins", "Unité 2: Le Club des Photographes", "Grammaire Avancée"),
            active = true
        ),
        CurriculumSubject(
            id = "german",
            nameEn = "German Language",
            nameAr = "اللغة الألمانية",
            trackIds = listOf("arts"),
            specializationIds = listOf("german"),
            sharedCore = false,
            units = listOf("Lektion 1: Feste und Feiertage", "Lektion 2: Verkehr und Reisen", "Grammatik & Schreiben"),
            active = true
        )
    )

    fun filterSubjectsForStudent(
        subjects: List<CurriculumSubject>,
        trackId: String,
        specializationId: String
    ): List<CurriculumSubject> {
        return subjects.filter { subject ->
            subject.active && (
                subject.sharedCore ||
                    (trackId in subject.trackIds &&
                        (subject.specializationIds.isEmpty() || specializationId in subject.specializationIds))
                )
        }
    }

    val starterContentItems: List<ContentItem> = listOf(
        ContentItem(
            id = "cnt_arabic_nahw_vid",
            trackId = "all",
            subjectId = "arabic",
            unitTitle = "النحو والصرف - المشتقات",
            lessonTitle = "إعراب الفعل المضارع ونصبه وجزمه",
            topicTitle = "أدوات الجزم والشرط",
            title = "شرح نصب وجزم الفعل المضارع بالتفصيل - بكالوريا 2027",
            description = "درس فيديو تفاعلي يشرح أدوات نصب وجزم المضارع وحالات اقتران جواب الشرط بالفاء.",
            contentType = "video",
            difficulty = "medium",
            status = "published",
            mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            bodyText = "نقاط الدرس:\n1. ينصب المضارع بعد (أن، لن، كي، حتى، لام التعليل، فاء السببية، لام الجحود).\n2. يجزم المضارع بعد أدوات الجزم (لم، لما، لام الأمر، لا الناهية) أو في أسلوب الشرط.\n3. يقترن جواب الشرط بالفاء في حالات: اسمية، طلبية، وبجامد، وبما، ولن، وقد، وبالتسويف.",
            durationSeconds = 480,
            pageCount = 0,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_arabic_book",
            trackId = "all",
            subjectId = "arabic",
            unitTitle = "النحو والصرف - المشتقات",
            lessonTitle = "الكتاب الوزاري المعتمد - اللغة العربية",
            topicTitle = "الوحدة الأولى: النحو والبلاغة",
            title = "كتاب الوزارة الرسمي في اللغة العربية 2027",
            description = "النسخة الرقمية الرسمية لمنهج اللغة العربية للبكالوريا المصرية متاحة للتنزيل والمطالعة دون إنترنت.",
            contentType = "pdf_book",
            difficulty = "medium",
            status = "published",
            mediaUrl = "https://quantum.edu.eg/books/arabic_2027.pdf",
            bodyText = """
                الفصل الأول: البلاغة التطبيقية والتذوق الأدبي
                التشبيه والاستعارة والكناية والمجاز المرسل تمثل الركائز الأساسية لفهم النصوص الأدبية الحديثة.
                
                أولاً: الإيجاز والإطناب:
                الإيجاز هو أداء المعاني الكثيرة بألفاظ قليلة وافية، وينقسم إلى إيجاز قصر وإيجاز حذف.
                أما الإطناب فهو زيادة اللفظ على المعنى لفائدة بلاغية مثل التوكيد أو التعليل أو التذييل.
                
                ثانياً: قواعد النحو التطبيقي:
                اسم الفاعل يعمل عمل فعله إذا كان معرفاً بـ (أل) دون شروط، وإذا كان مجرداً من (أل) يشترط أن يدل على الحال أو الاستقبال ويعتمد على مبتدأ أو نفي أو استفهام أو موصوف.
                
                تدريب تطبيقي:
                استخرج المشتق العامل وبين معموله في الجملة: (أفاهم الطالب الدرس؟).
                الحل: فاهم اسم فاعل اعتمد على استفهام، ومعموله (الطالب) فاعل سد مسد الخبر، و(الدرس) مفعول به.
            """.trimIndent(),
            durationSeconds = 0,
            pageCount = 12,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_english_summary",
            trackId = "all",
            subjectId = "english",
            unitTitle = "Unit 1: Academic Innovation",
            lessonTitle = "Past Perfect vs Past Simple & Academic Essay",
            topicTitle = "Grammar & Writing",
            title = "Complete Unit 1 Summary & Essay Models",
            description = "Concise revision sheet covering vocabulary collocations, past tense sequencing, and thesis construction.",
            contentType = "summary",
            difficulty = "easy",
            status = "published",
            mediaUrl = "",
            bodyText = """
                1. Tense Sequencing:
                - Use Past Perfect (had + P.P.) for the earlier action before a Past Simple event.
                - Example: "By the time the researcher published the paper, she had verified all results."
                
                2. High-Frequency Baccalaureate Vocabulary:
                - breakthrough (n.): sudden dramatic discovery
                - sustainable (adj.): able to continue over time
                - allocate (v.): distribute resources for a specific purpose
                
                3. Essay Structure Checklist:
                - Hook + Background + Clear Thesis Statement in Intro.
                - Topic Sentence + Evidence + Analysis in Body Paragraphs.
                - Restated Thesis + Forward-Looking Conclusion.
            """.trimIndent(),
            durationSeconds = 0,
            pageCount = 6,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_history_book",
            trackId = "all",
            subjectId = "history",
            unitTitle = "الفصل الأول: الحضارة المصرية والإسلامية",
            lessonTitle = "ملامح التنظيم الإداري والعمراني في مصر",
            topicTitle = "التاريخ الحضاري",
            title = "موسوعة التاريخ المصري الحديث والمعاصر - ملخص شامل",
            description = "مرجع منظم لأهم التواريخ والأحداث والتحليلات السياسية والاجتماعية للبكالوريا 2027.",
            contentType = "pdf_book",
            difficulty = "medium",
            status = "published",
            mediaUrl = "https://quantum.edu.eg/books/history_2027.pdf",
            bodyText = """
                الوحدة الأولى: بناء الدولة الحديثة
                شهد مطلع القرن التاسع عشر تحولات جذرية في البنية الاقتصادية والإدارية والتعليمية لمصر.
                
                المحور الأول: النهضة التعليمية والعلمية
                تم تأسيس المدارس العليا وإرسال البعثات العلمية إلى أوروبا، مما أدى إلى بروز جيل جديد من المفكرين والمهندسين والأطباء.
                
                المحور الثاني: تحليل الوثائق التاريخية
                عند قراءة أي وثيقة تاريخية يجب تحديد: السياق الزمني، الجهة المصدرة، الهدف المباشر، والأثر طويل المدى على المجتمع المصري.
            """.trimIndent(),
            durationSeconds = 0,
            pageCount = 10,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_physics_vid",
            trackId = "medicine",
            subjectId = "physics",
            unitTitle = "Wave Motion & Sound",
            lessonTitle = "Simple Harmonic Motion & Wave Equation",
            topicTitle = "Frequency, Wavelength & Phase",
            title = "Wave Motion & Interference Mastery (Video Lesson)",
            description = "Visual breakdown of v = f * lambda, constructive/destructive interference, and exam problem solving.",
            contentType = "video",
            difficulty = "hard",
            status = "published",
            mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            bodyText = "Key Equations:\n- v = f * lambda\n- T = 1 / f\n- Path difference for constructive interference = m * lambda\n- Path difference for destructive interference = (m + 0.5) * lambda",
            durationSeconds = 653,
            pageCount = 0,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_math_notes",
            trackId = "medicine",
            subjectId = "mathematics",
            unitTitle = "Calculus: Limits & Continuity",
            lessonTitle = "Evaluating Indeterminate Forms 0/0",
            topicTitle = "Factoring, Conjugates & L'Hôpital Intuition",
            title = "Calculus Limits & Continuity Workbook",
            description = "Worked examples and official exam models for limits at infinity and trigonometric limits.",
            contentType = "exam_model",
            difficulty = "hard",
            status = "published",
            mediaUrl = "",
            bodyText = """
                Important Standard Limits:
                1. lim(x->0) sin(ax)/x = a
                2. lim(x->0) tan(ax)/x = a
                3. lim(x->a) (x^n - a^n)/(x - a) = n * a^(n-1)
                
                Solved Problem:
                Evaluate lim(x->2) (x^2 - 4)/(x - 2).
                Factor numerator: (x - 2)(x + 2)/(x - 2) = x + 2 -> 4.
            """.trimIndent(),
            durationSeconds = 0,
            pageCount = 8,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_chem_book",
            trackId = "engineering",
            subjectId = "chemistry",
            unitTitle = "Atomic Structure & Quantum Numbers",
            lessonTitle = "Principal, Azimuthal, Magnetic & Spin Numbers",
            topicTitle = "Electron Configuration",
            title = "Quantum Numbers & Orbitals Reference Guide",
            description = "Official guide to n, l, ml, ms quantum numbers, Hund's rule, and Pauli exclusion principle.",
            contentType = "pdf_book",
            difficulty = "medium",
            status = "published",
            mediaUrl = "",
            bodyText = """
                The 4 Quantum Numbers:
                1. Principal (n): Energy level (1, 2, 3, ...), max electrons = 2n^2.
                2. Azimuthal (l): Sublevel shape (s=0, p=1, d=2, f=3).
                3. Magnetic (ml): Orbital orientation from -l to +l.
                4. Spin (ms): +1/2 or -1/2.
            """.trimIndent(),
            durationSeconds = 0,
            pageCount = 9,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_prog_vid",
            trackId = "engineering",
            subjectId = "programming",
            unitTitle = "Algorithms & Complexity",
            lessonTitle = "Big-O Notation & Binary Search",
            topicTitle = "Time & Space Analysis",
            title = "Algorithms & Big-O Analysis - Video Workshop",
            description = "Step-by-step analysis of O(1), O(log n), O(n), and O(n log n) with live trace tables.",
            contentType = "video",
            difficulty = "medium",
            status = "published",
            mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            bodyText = "Binary Search divides the sorted search space in half each iteration, achieving O(log n) worst-case time complexity.",
            durationSeconds = 410,
            pageCount = 0,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_acc_summary",
            trackId = "business",
            subjectId = "accounting",
            unitTitle = "Financial Statements",
            lessonTitle = "Balance Sheet & Income Statement",
            topicTitle = "Assets = Liabilities + Equity",
            title = "Accounting Principles & Financial Statements",
            description = "Complete preparation notes for Balance Sheet reconciliation and adjusting entries.",
            contentType = "lesson_note",
            difficulty = "medium",
            status = "published",
            mediaUrl = "",
            bodyText = "Fundamental Accounting Equation:\nAssets = Liabilities + Owner's Equity.\nRevenue increases Equity; Expenses decrease Equity.",
            durationSeconds = 0,
            pageCount = 5,
            authorId = "system_curriculum"
        ),
        ContentItem(
            id = "cnt_psych_notes",
            trackId = "arts",
            subjectId = "psychology",
            unitTitle = "Cognitive Processes",
            lessonTitle = "Attention, Perception & Working Memory",
            topicTitle = "Information Processing Model",
            title = "مذكرة علم النفس المعرفي - الانتباه والإدراك والذاكرة",
            description = "ملخص تفاعلي للعوامل الموضوعية والذاتية للانتباه وقوانين الإدراك الحسي.",
            contentType = "summary",
            difficulty = "easy",
            status = "published",
            mediaUrl = "",
            bodyText = "العوامل المؤثرة في الانتباه:\nأولاً العوامل الخارجية: شدة المثير، تكرار المثير، تغير المثير، موضع المثير.\nثانياً العوامل الداخلية: الدوافع والحاجات، التهيؤ الذهني، الميول.",
            durationSeconds = 0,
            pageCount = 6,
            authorId = "system_curriculum"
        )
    )

    val starterExams: List<Exam> = listOf(
        Exam(
            id = "exam_arabic_core_1",
            trackId = "all",
            subjectId = "arabic",
            title = "امتحان اللغة العربية الشامل - بكالوريا 2027",
            description = "اختبار متدرج في النحو والبلاغة والأدب الحديث.",
            difficulty = "medium",
            examType = "mcq",
            durationMinutes = 20,
            questionCount = 5,
            status = "published",
            questions = listOf(
                mapOf(
                    "id" to "q1",
                    "type" to "mcq",
                    "prompt" to "متى يقترن جواب الشرط بالفاء وجوباً؟",
                    "options" to listOf(
                        "إذا كان جملة اسمية أو طلبية أو مسبوقة بـ (قد / لن / ما / التسويف)",
                        "إذا كان فعلاً ماضياً ثلاثياً مجرداً فقط",
                        "إذا كان الفعل المضارع مرفوعاً بثبوت النون فقط",
                        "لا يقترن جواب الشرط بالفاء مطلقاً"
                    ),
                    "correctIndex" to 0,
                    "explanation" to "يقترن جواب الشرط بالفاء في البيت الشهير: اسمية طلبية وبجامد وبما ولن وقد وبالتسويف."
                ),
                mapOf(
                    "id" to "q2",
                    "type" to "mcq",
                    "prompt" to "في الجملة: (أمعطٍ الغنيُّ الفقيرَ صدقةً؟)، ما إعراب كلمة (الفقيرَ)؟",
                    "options" to listOf("فاعل مرفوع", "مفعول به أول منصوب", "مفعول به ثانٍ منصوب", "مضاف إليه مجرور"),
                    "correctIndex" to 1,
                    "explanation" to "(معطٍ) اسم فاعل يعمل عمل فعله المتعدي لمفعولين؛ الغني فاعل سد مسد الخبر، والفقير مفعول به أول، وصدقة مفعول به ثانٍ."
                ),
                mapOf(
                    "id" to "q3",
                    "type" to "mcq",
                    "prompt" to "أي من الأدوات التالية ينصب الفعل المضارع بشرط أن يسبق بنفي أو طلب؟",
                    "options" to listOf("لن", "كي", "فاء السببية", "لم"),
                    "correctIndex" to 2,
                    "explanation" to "فاء السببية تنصب المضارع بشرط أن تُسبق بنفي محض أو طلب (أمر، نهي، استفهام، تمنٍ، رجاء)."
                ),
                mapOf(
                    "id" to "q4",
                    "type" to "mcq",
                    "prompt" to "من سمات الإيجاز بالحذف في البلاغة العربية:",
                    "options" to listOf(
                        "زيادة ألفاظ للتأكيد",
                        "تقدير محذوف يفهم من السياق لإثارة الذهن",
                        "تكرار الجملة مرتين",
                        "استخدام الترادف اللفظي"
                    ),
                    "correctIndex" to 1,
                    "explanation" to "إيجاز الحذف يعتمد على حذف كلمة أو جملة مع وجود قرينة تدل عليها، مما يشد انتباه القارئ."
                ),
                mapOf(
                    "id" to "q5",
                    "type" to "mcq",
                    "prompt" to "ما نوع الواو في قولنا: (لا تنهَ عن خلق وتأتيَ مثله)؟",
                    "options" to listOf("واو العطف", "واو المعية الناصبة للمضارع", "واو القسم", "واو الحال"),
                    "correctIndex" to 1,
                    "explanation" to "واو المعية المسبوقة بطلب تنصب الفعل المضارع بعدها (تأتيَ)."
                )
            ),
            authorId = "system_curriculum"
        ),
        Exam(
            id = "exam_english_core_1",
            trackId = "all",
            subjectId = "english",
            title = "English Baccalaureate Diagnostic Exam",
            description = "Grammar, academic vocabulary, and reading comprehension practice.",
            difficulty = "easy",
            examType = "mixed",
            durationMinutes = 15,
            questionCount = 5,
            status = "published",
            questions = listOf(
                mapOf(
                    "id" to "q1",
                    "type" to "mcq",
                    "prompt" to "By the time the semester ended, the students _____ four major projects.",
                    "options" to listOf("completed", "had completed", "have completed", "will complete"),
                    "correctIndex" to 1,
                    "explanation" to "Use Past Perfect ('had completed') for an action finished before another past event."
                ),
                mapOf(
                    "id" to "q2",
                    "type" to "mcq",
                    "prompt" to "Which word best means 'able to be maintained over the long term without depleting resources'?",
                    "options" to listOf("temporary", "sustainable", "fragile", "ambiguous"),
                    "correctIndex" to 1,
                    "explanation" to "'Sustainable' describes practices that can continue responsibly over time."
                ),
                mapOf(
                    "id" to "q3",
                    "type" to "mcq",
                    "prompt" to "No sooner _____ the experiment started than the sensor recorded a peak.",
                    "options" to listOf("had", "did", "was", "has"),
                    "correctIndex" to 0,
                    "explanation" to "Negative inversion with 'No sooner' takes 'had + subject + past participle ... than'."
                ),
                mapOf(
                    "id" to "q4",
                    "type" to "mcq",
                    "prompt" to "A strong thesis statement in an argumentative essay should:",
                    "options" to listOf(
                        "Only ask a question without taking a stance",
                        "State a clear, debatable claim and preview the essay direction",
                        "Appear only in the final sentence of the conclusion",
                        "List unrelated statistics"
                    ),
                    "correctIndex" to 1,
                    "explanation" to "An effective thesis makes a focused claim that the body paragraphs support."
                ),
                mapOf(
                    "id" to "q5",
                    "type" to "essay",
                    "prompt" to "Write 2-3 sentences explaining how digital libraries help Egyptian Baccalaureate students prepare effectively.",
                    "options" to emptyList<String>(),
                    "correctIndex" to 0,
                    "explanation" to "Model answer highlights offline access, organized summaries, and targeted exam practice."
                )
            ),
            authorId = "system_curriculum"
        ),
        Exam(
            id = "exam_physics_med_1",
            trackId = "medicine",
            subjectId = "physics",
            title = "Physics: Waves & Optics Challenge Exam",
            description = "High-yield quantitative problems for Medicine & Life Sciences students.",
            difficulty = "hard",
            examType = "mcq",
            durationMinutes = 25,
            questionCount = 4,
            status = "published",
            questions = listOf(
                mapOf(
                    "id" to "q1",
                    "type" to "mcq",
                    "prompt" to "A wave travels at 340 m/s with a frequency of 170 Hz. What is its wavelength?",
                    "options" to listOf("0.5 m", "2.0 m", "170 m", "57800 m"),
                    "correctIndex" to 1,
                    "explanation" to "lambda = v / f = 340 / 170 = 2.0 meters."
                ),
                mapOf(
                    "id" to "q2",
                    "type" to "mcq",
                    "prompt" to "For constructive interference of two coherent waves, the path difference equals:",
                    "options" to listOf("m * lambda", "(m + 0.5) * lambda", "lambda / 4", "0.25 * m * lambda"),
                    "correctIndex" to 0,
                    "explanation" to "Constructive interference occurs when path difference is an integer multiple of wavelength (m * lambda)."
                ),
                mapOf(
                    "id" to "q3",
                    "type" to "mcq",
                    "prompt" to "When light passes from air into glass (higher refractive index), its:",
                    "options" to listOf(
                        "Frequency increases and speed increases",
                        "Frequency remains constant and wavelength decreases",
                        "Wavelength increases and frequency decreases",
                        "Speed remains constant"
                    ),
                    "correctIndex" to 1,
                    "explanation" to "Frequency depends only on the source; entering a denser medium slows the wave and shortens wavelength."
                ),
                mapOf(
                    "id" to "q4",
                    "type" to "mcq",
                    "prompt" to "If the periodic time T of a simple pendulum is 0.04 s, its frequency is:",
                    "options" to listOf("25 Hz", "4 Hz", "0.04 Hz", "40 Hz"),
                    "correctIndex" to 0,
                    "explanation" to "f = 1 / T = 1 / 0.04 = 25 Hz."
                )
            ),
            authorId = "system_curriculum"
        ),
        Exam(
            id = "exam_programming_eng_1",
            trackId = "engineering",
            subjectId = "programming",
            title = "Programming & Algorithms Assessment",
            description = "Complexity, recursion, and data structures for Engineering & CS track.",
            difficulty = "medium",
            examType = "mcq",
            durationMinutes = 20,
            questionCount = 4,
            status = "published",
            questions = listOf(
                mapOf(
                    "id" to "q1",
                    "type" to "mcq",
                    "prompt" to "What is the worst-case time complexity of Binary Search on a sorted array of n elements?",
                    "options" to listOf("O(1)", "O(log n)", "O(n)", "O(n^2)"),
                    "correctIndex" to 1,
                    "explanation" to "Binary Search halves the search range every comparison -> O(log n)."
                ),
                mapOf(
                    "id" to "q2",
                    "type" to "mcq",
                    "prompt" to "Which data structure follows LIFO (Last-In, First-Out) ordering?",
                    "options" to listOf("Queue", "Stack", "Hash Table", "Linked Graph"),
                    "correctIndex" to 1,
                    "explanation" to "A Stack pushes and pops from the top, implementing Last-In, First-Out."
                ),
                mapOf(
                    "id" to "q3",
                    "type" to "mcq",
                    "prompt" to "In Object-Oriented Programming, hiding internal fields behind controlled methods is called:",
                    "options" to listOf("Encapsulation", "Recursion", "Compilation", "Fragmentation"),
                    "correctIndex" to 0,
                    "explanation" to "Encapsulation bundles data and restricts direct external mutation."
                ),
                mapOf(
                    "id" to "q4",
                    "type" to "mcq",
                    "prompt" to "Which sorting algorithm has guaranteed O(n log n) worst-case time complexity?",
                    "options" to listOf("Bubble Sort", "Insertion Sort", "Merge Sort", "Selection Sort"),
                    "correctIndex" to 2,
                    "explanation" to "Merge Sort consistently runs in O(n log n) across best, average, and worst cases."
                )
            ),
            authorId = "system_curriculum"
        )
    )
}
