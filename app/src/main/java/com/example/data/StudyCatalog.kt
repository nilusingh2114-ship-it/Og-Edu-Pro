package com.example.data

import com.example.model.BatchCourse
import com.example.model.ChapterTopic
import com.example.model.ExamGoal
import com.example.model.LectureItem
import com.example.model.MockTest
import com.example.model.PlatformTrack
import com.example.model.QuizQuestion

object StudyCatalog {

    val batches: List<BatchCourse> = listOf(
        BatchCourse(
            id = "pw_arjuna_jee",
            title = "Arjuna JEE 2026",
            subtitle = "Complete Class 11th + JEE Main & Advanced Foundation",
            track = PlatformTrack.PW,
            examGoal = ExamGoal.JEE,
            targetClass = "Class 11 • JEE",
            facultySummary = "Physics, Chemistry & Maths Ranker Faculty",
            scheduleText = "Mon–Sat • 2 Live Classes Daily + DPP",
            subjects = listOf("Physics", "Chemistry", "Maths"),
            lectures = listOf(
                LectureItem(
                    id = "arjuna_phy_01",
                    batchId = "pw_arjuna_jee",
                    subject = "Physics",
                    chapter = "Kinematics 1D & 2D",
                    title = "L01: Projectile Motion, Range & Trajectory Equation",
                    teacher = "Rajwant Sir Style • PW Physics",
                    durationMinutes = 78,
                    isLiveSession = true,
                    keyConcepts = listOf(
                        "Horizontal & vertical components are independent: ax = 0, ay = -g",
                        "Equation of trajectory: y = x tan(θ) - (g x²) / (2 u² cos²(θ))",
                        "Maximum range at θ = 45°; complementary angles θ and 90°-θ give same R"
                    ),
                    dppSummary = "DPP-04: 15 JEE PYQs on oblique projectile, tower projection & river-boat problems.",
                    boardNotes = "Remember: Speed is minimum at the highest point (v = u cos θ), while acceleration remains g downwards throughout the flight.",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Frame of Reference & Ground-to-Ground Projection"),
                        ChapterTopic("18:20", 1100, "Derivation of Time of Flight & Max Height"),
                        ChapterTopic("41:10", 2470, "Trajectory Equation & JEE Shortcut Form"),
                        ChapterTopic("62:00", 3720, "PYQ Marathon: Projectile on Inclined Plane")
                    )
                ),
                LectureItem(
                    id = "arjuna_chem_01",
                    batchId = "pw_arjuna_jee",
                    subject = "Chemistry",
                    chapter = "Atomic Structure",
                    title = "L02: Bohr Model, Hydrogen Spectrum & Quantum Numbers",
                    teacher = "Pankaj Sir Style • PW Chemistry",
                    durationMinutes = 68,
                    isLiveSession = false,
                    keyConcepts = listOf(
                        "Radius rn = 0.529 × (n² / Z) Å; Velocity vn = 2.18×10⁶ × (Z / n) m/s",
                        "Energy En = -13.6 × (Z² / n²) eV/atom",
                        "Rydberg formula: 1/λ = R Z² (1/n1² - 1/n2²)"
                    ),
                    dppSummary = "DPP-02: 12 numericals on Lyman, Balmer spectral lines & orbital nodes (n - l - 1).",
                    boardNotes = "Total nodes = n - 1, Radial nodes = n - l - 1, Angular nodes = l.",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Bohr Postulates & Quantization of Angular Momentum"),
                        ChapterTopic("22:15", 1335, "Hydrogen Spectral Series Shortcut"),
                        ChapterTopic("48:30", 2910, "Quantum Numbers (n, l, m, s) & Node Rules")
                    )
                ),
                LectureItem(
                    id = "arjuna_math_01",
                    batchId = "pw_arjuna_jee",
                    subject = "Maths",
                    chapter = "Quadratic Equations",
                    title = "L01: Location of Roots & Symmetric Expressions",
                    teacher = "Sachin Sir Style • PW Maths",
                    durationMinutes = 84,
                    isLiveSession = true,
                    keyConcepts = listOf(
                        "For ax² + bx + c = 0: α + β = -b/a and αβ = c/a",
                        "Both roots > k iff D ≥ 0, -b/2a > k, and a·f(k) > 0",
                        "Exactly one root in (k1, k2) iff f(k1)·f(k2) < 0"
                    ),
                    dppSummary = "DPP-03: 14 rank-booster problems on common roots & range of rational quadratics.",
                    boardNotes = "Always check the sign of leading coefficient 'a' before sketching the parabola!",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Nature of Roots & Discriminant Cases"),
                        ChapterTopic("26:00", 1560, "Common Roots Condition (One & Both)"),
                        ChapterTopic("54:20", 3260, "6 Golden Cases of Location of Roots")
                    )
                )
            )
        ),
        BatchCourse(
            id = "pw_lakshya_jee",
            title = "Lakshya JEE 2026",
            subtitle = "Class 12th Boards + JEE Main & Advanced Target Batch",
            track = PlatformTrack.PW,
            examGoal = ExamGoal.JEE,
            targetClass = "Class 12 • JEE",
            facultySummary = "Top JEE Rankers Faculty Team",
            scheduleText = "Daily 4:00 PM & 6:30 PM • Test Every Sunday",
            subjects = listOf("Physics", "Chemistry", "Maths"),
            lectures = listOf(
                LectureItem(
                    id = "lakshya_phy_01",
                    batchId = "pw_lakshya_jee",
                    subject = "Physics",
                    chapter = "Electrostatics",
                    title = "L03: Gauss Law Applications & Electric Flux Through Shells",
                    teacher = "Saleem Sir Style • PW Physics",
                    durationMinutes = 90,
                    isLiveSession = true,
                    keyConcepts = listOf(
                        "Gauss Law: ∮ E·dA = q_enclosed / ε₀",
                        "Electric field inside a uniformly charged hollow sphere is zero",
                        "Infinite line charge E = λ / (2πε₀r); Plane sheet E = σ / (2ε₀)"
                    ),
                    dppSummary = "DPP-05: 15 problems on cube flux symmetry & concentric conducting shells.",
                    boardNotes = "Flux depends ONLY on charge enclosed inside the Gaussian surface, while E on the surface depends on ALL charges.",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Area Vector & Electric Flux Intuition"),
                        ChapterTopic("28:10", 1690, "Symmetric Cube & Hemisphere Flux Tricks"),
                        ChapterTopic("58:00", 3480, "Conducting Shells & Earthing Concepts")
                    )
                ),
                LectureItem(
                    id = "lakshya_math_01",
                    batchId = "pw_lakshya_jee",
                    subject = "Maths",
                    chapter = "Definite Integration",
                    title = "L04: King's Property & Newton-Leibniz Differentiation",
                    teacher = "Tarun Sir Style • PW Maths",
                    durationMinutes = 82,
                    isLiveSession = false,
                    keyConcepts = listOf(
                        "King's Rule: ∫[a..b] f(x)dx = ∫[a..b] f(a + b - x)dx",
                        "Queen's Rule: ∫[0..2a] f(x)dx = 2∫[0..a] f(x)dx if f(2a-x)=f(x)",
                        "Leibniz Rule: d/dx ∫[g(x)..h(x)] f(t)dt = f(h(x))h'(x) - f(g(x))g'(x)"
                    ),
                    dppSummary = "DPP-06: 12 JEE Advanced integrals using King's + Queen's property.",
                    boardNotes = "Whenever trigonometric limits 0 to π/2 or 0 to π appear, test King's Property first!",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "King's Property Proof & Instant Sums"),
                        ChapterTopic("35:00", 2100, "Leibniz Rule on Variable Limits"),
                        ChapterTopic("61:40", 3700, "2024-25 JEE Main PYQ Solving")
                    )
                )
            )
        ),
        BatchCourse(
            id = "pw_yakeen_neet",
            title = "Yakeen NEET 2026",
            subtitle = "NCERT Line-by-Line + 700+ Score Booster for NEET UG",
            track = PlatformTrack.PW,
            examGoal = ExamGoal.NEET,
            targetClass = "NEET • Dropper & 12th",
            facultySummary = "NCERT Biology, Organic & Physics Specialists",
            scheduleText = "Mon–Sat • 3 Classes/Day + NCERT Punch",
            subjects = listOf("Biology", "Physics", "Chemistry"),
            lectures = listOf(
                LectureItem(
                    id = "yakeen_bio_01",
                    batchId = "pw_yakeen_neet",
                    subject = "Biology",
                    chapter = "Human Physiology",
                    title = "L01: Cardiac Cycle, ECG Waves & Double Circulation",
                    teacher = "Samapti Ma'am Style • PW Bio",
                    durationMinutes = 75,
                    isLiveSession = true,
                    keyConcepts = listOf(
                        "Cardiac cycle = 0.8 sec; Stroke volume ≈ 70 mL; Cardiac output ≈ 5 L/min",
                        "P wave = Atrial depolarization; QRS = Ventricular depolarization; T wave = Ventricular repolarization",
                        "Lubb (S1) = AV valve closure; Dubb (S2) = Semilunar valve closure"
                    ),
                    dppSummary = "NCERT Punch-04: 25 statement-based & assertion-reason NEET MCQs.",
                    boardNotes = "Count QRS complexes in an ECG strip to determine the heart beat rate per minute!",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "SA Node & Conducting System of Heart"),
                        ChapterTopic("24:00", 1440, "0.8s Cardiac Cycle Phases & Joint Diastole"),
                        ChapterTopic("50:30", 3030, "ECG P-QRS-T Clinical NEET Questions")
                    )
                ),
                LectureItem(
                    id = "yakeen_chem_01",
                    batchId = "pw_yakeen_neet",
                    subject = "Chemistry",
                    chapter = "Chemical Bonding",
                    title = "L02: VSEPR Theory, Hybridization & Molecular Orbital Theory",
                    teacher = "Mohit Sir Style • PW Chemistry",
                    durationMinutes = 72,
                    isLiveSession = false,
                    keyConcepts = listOf(
                        "Steric Number = ½ (Valence e⁻ + Monovalent atoms - Cation + Anion)",
                        "Bond Order = ½ (Nb - Na); O₂ is paramagnetic due to 2 unpaired e⁻ in π*2p",
                        "Bent's Rule: More electronegative atom prefers orbital with less s-character"
                    ),
                    dppSummary = "DPP-03: 20 rapid-fire NEET questions on shapes & bond angles.",
                    boardNotes = "Remember: N₂⁺ has B.O = 2.5 and is paramagnetic; CO and CN⁻ are isoelectronic with B.O = 3.0.",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Fast Hybridization Trick for NEET"),
                        ChapterTopic("31:20", 1880, "VSEPR Lone-Pair Repulsion Order"),
                        ChapterTopic("54:00", 3240, "MOT Energy Diagram <=14 vs >14 Electrons")
                    )
                )
            )
        ),
        BatchCourse(
            id = "nt_aarambh_10",
            title = "Aarambh 10th 2026",
            subtitle = "Next Toppers Class 10 CBSE Boards • 98%+ Mastery Batch",
            track = PlatformTrack.NEXT_TOPPERS,
            examGoal = ExamGoal.CBSE_10,
            targetClass = "Class 10 • Boards",
            facultySummary = "Science, Maths & SST Storyteller Mentors",
            scheduleText = "Daily 5:00 PM & 8:00 PM • Handwritten Notes",
            subjects = listOf("Science", "Maths", "Social Science"),
            lectures = listOf(
                LectureItem(
                    id = "aarambh_sci_01",
                    batchId = "nt_aarambh_10",
                    subject = "Science",
                    chapter = "Carbon & Its Compounds",
                    title = "L01: Covalent Bonding, Homologous Series & IUPAC Naming",
                    teacher = "Prashant Sir Style • Next Toppers",
                    durationMinutes = 64,
                    isLiveSession = true,
                    keyConcepts = listOf(
                        "Carbon shows tetravalency & catenation forming strong covalent bonds",
                        "Homologous series members differ by -CH₂- unit (14 u molecular mass)",
                        "Esterification: CH₃COOH + C₂H₅OH → CH₃COOC₂H₅ + H₂O (sweet smelling)"
                    ),
                    dppSummary = "Topper Sheet-01: 15 NCERT Exemplar + CBSE Competency Case-Study Questions.",
                    boardNotes = "Board Exam Tip: Always write concentrated H₂SO₄ over the arrow in dehydration & esterification reactions!",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Why Carbon Forms Only Covalent Bonds"),
                        ChapterTopic("19:45", 1185, "Allotropes: Diamond, Graphite & Fullerene"),
                        ChapterTopic("42:10", 2530, "Ethanol, Ethanoic Acid & Micelle Action")
                    )
                ),
                LectureItem(
                    id = "aarambh_math_01",
                    batchId = "nt_aarambh_10",
                    subject = "Maths",
                    chapter = "Trigonometry",
                    title = "L02: Trigonometric Identities & Heights-Distances Board Marathon",
                    teacher = "Shobhit Sir Style • Next Toppers",
                    durationMinutes = 70,
                    isLiveSession = true,
                    keyConcepts = listOf(
                        "sin²θ + cos²θ = 1; 1 + tan²θ = sec²θ; 1 + cot²θ = csc²θ",
                        "Convert everything into sin θ & cos θ when stuck in RHS = LHS proofs",
                        "Angle of elevation = Angle of depression (alternate interior angles)"
                    ),
                    dppSummary = "Board PYQ Pack: 12 most repeated 3-mark & 5-mark trigonometry proofs.",
                    boardNotes = "Never skip drawing a neat labelled right-angled triangle diagram in Section D questions!",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Identity Proof Strategy (3 Golden Moves)"),
                        ChapterTopic("27:30", 1650, "NCERT Ex 8.4 Most Repeated 5-Mark Proofs"),
                        ChapterTopic("51:00", 3060, "Cloud-Lake Reflection Height Problem")
                    )
                ),
                LectureItem(
                    id = "aarambh_sst_01",
                    batchId = "nt_aarambh_10",
                    subject = "Social Science",
                    chapter = "Nationalism in India",
                    title = "L01: Non-Cooperation to Civil Disobedience Storyline",
                    teacher = "Digraj Sir Style • Next Toppers",
                    durationMinutes = 58,
                    isLiveSession = false,
                    keyConcepts = listOf(
                        "1917 Champaran (Indigo), 1917 Kheda (Crop failure), 1918 Ahmedabad (Mill workers)",
                        "Rowlatt Act 1919 & Jallianwala Bagh Massacre (13 April 1919)",
                        "Dandi March (12 March – 6 April 1930) launched Civil Disobedience Movement"
                    ),
                    dppSummary = "Map Work + 5-Point Answer Writing Framework for CBSE Boards.",
                    boardNotes = "Write board answers in 5 crisp bullet points with underlined keywords and exact years.",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Impact of WWI & Idea of Satyagraha"),
                        ChapterTopic("21:00", 1260, "Khilafat & Non-Cooperation in Towns/Countryside"),
                        ChapterTopic("40:30", 2430, "Salt March & Limits of Civil Disobedience")
                    )
                )
            )
        ),
        BatchCourse(
            id = "nt_prarambh_9",
            title = "Prarambh 9th Foundation",
            subtitle = "Class 9th Strong Base for Boards + Olympiad Readiness",
            track = PlatformTrack.NEXT_TOPPERS,
            examGoal = ExamGoal.FOUNDATION,
            targetClass = "Class 9 • Foundation",
            facultySummary = "Core Concept Builders • Science & Maths",
            scheduleText = "Mon–Fri • 6:00 PM • Weekly Sunday Quiz",
            subjects = listOf("Science", "Maths"),
            lectures = listOf(
                LectureItem(
                    id = "prarambh_sci_01",
                    batchId = "nt_prarambh_9",
                    subject = "Science",
                    chapter = "Force & Laws of Motion",
                    title = "L01: Newton's 3 Laws, Momentum & Recoil Velocity",
                    teacher = "Prashant Sir Style • Next Toppers",
                    durationMinutes = 56,
                    isLiveSession = false,
                    keyConcepts = listOf(
                        "1st Law defines inertia (mass is measure of inertia)",
                        "2nd Law: F = dp/dt = ma (SI unit Newton = kg·m/s²)",
                        "3rd Law & Conservation of Momentum: m₁u₁ + m₂u₂ = m₁v₁ + m₂v₂"
                    ),
                    dppSummary = "Foundation Sheet-02: 10 gun-bullet recoil & cricket fielder numericals.",
                    boardNotes = "Action and reaction act on TWO DIFFERENT bodies, so they never cancel each other!",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Balanced vs Unbalanced Forces"),
                        ChapterTopic("20:15", 1215, "Momentum & F = ma Derivation"),
                        ChapterTopic("39:00", 2340, "Conservation of Linear Momentum")
                    )
                ),
                LectureItem(
                    id = "prarambh_math_01",
                    batchId = "nt_prarambh_9",
                    subject = "Maths",
                    chapter = "Number Systems",
                    title = "L01: Rationalization & Laws of Exponents for Real Numbers",
                    teacher = "Shobhit Sir Style • Next Toppers",
                    durationMinutes = 52,
                    isLiveSession = false,
                    keyConcepts = listOf(
                        "Rationalizing factor of (√a + √b) is (√a - √b)",
                        "a^m · a^n = a^(m+n); (a^m)^n = a^(mn); a^(-n) = 1/a^n",
                        "Non-terminating non-recurring decimals are irrational"
                    ),
                    dppSummary = "Practice Pack-01: 12 Olympiad-touch simplification questions.",
                    boardNotes = "Always apply (a+b)(a-b) = a² - b² in denominator rationalization.",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "p/q Conversion of Recurring Decimals"),
                        ChapterTopic("24:00", 1440, "Surds & Rationalization Tricks")
                    )
                )
            )
        ),
        BatchCourse(
            id = "nt_abhay_12",
            title = "Abhay 12th Boards",
            subtitle = "Class 12th Fast-Track PYQ & Derivation Booster",
            track = PlatformTrack.NEXT_TOPPERS,
            examGoal = ExamGoal.CBSE_12,
            targetClass = "Class 12 • Boards",
            facultySummary = "Board Derivation & Case-Study Experts",
            scheduleText = "Tue–Sun • 7:00 PM • Sample Paper Drills",
            subjects = listOf("Physics", "Maths", "Chemistry"),
            lectures = listOf(
                LectureItem(
                    id = "abhay_phy_01",
                    batchId = "nt_abhay_12",
                    subject = "Physics",
                    chapter = "Ray Optics",
                    title = "L01: Lens Maker's Formula & Compound Microscope Derivation",
                    teacher = "Next Toppers 12th Physics",
                    durationMinutes = 66,
                    isLiveSession = true,
                    keyConcepts = listOf(
                        "1/f = (μ₂/μ₁ - 1)(1/R₁ - 1/R₂)",
                        "Refraction at spherical surface: μ₂/v - μ₁/u = (μ₂ - μ₁)/R",
                        "Magnifying power of compound microscope (D): m = (L/f₀)(1 + D/fe)"
                    ),
                    dppSummary = "5-Mark Derivation Sheet: Ray diagrams + sign convention checklist.",
                    boardNotes = "Always draw arrowheads on EVERY light ray in CBSE board diagrams or 0.5 marks are deducted.",
                    topics = listOf(
                        ChapterTopic("00:00", 0, "Sign Convention & Spherical Refraction"),
                        ChapterTopic("25:00", 1500, "Lens Maker's 5-Mark Proof"),
                        ChapterTopic("48:00", 2880, "Telescope & Microscope Ray Diagrams")
                    )
                )
            )
        )
    )

    val mockTests: List<MockTest> = listOf(
        MockTest(
            id = "test_jee_kinematics",
            title = "Kinematics & Projectile Ranker Test",
            track = PlatformTrack.PW,
            subject = "Physics",
            examLabel = "JEE Main Pattern (+4 / -1)",
            durationMinutes = 10,
            marksPerCorrect = 4,
            negativeMarks = 1,
            questions = listOf(
                QuizQuestion(
                    id = "q1",
                    prompt = "A projectile is thrown with speed u at angle θ. What is its speed at the highest point of its trajectory?",
                    options = listOf("0", "u sin θ", "u cos θ", "u tan θ"),
                    correctIndex = 2,
                    explanation = "At the highest point, the vertical velocity vy = 0, while the horizontal component ux = u cos θ remains constant throughout."
                ),
                QuizQuestion(
                    id = "q2",
                    prompt = "For a given initial speed u, two projection angles give the same horizontal range on level ground. If one angle is 32°, the other is:",
                    options = listOf("45°", "58°", "64°", "48°"),
                    correctIndex = 1,
                    explanation = "Complementary angles θ and (90° - θ) produce identical horizontal range R. 90° - 32° = 58°."
                ),
                QuizQuestion(
                    id = "q3",
                    prompt = "At what angle of projection is the horizontal range equal to 4 times the maximum height achieved?",
                    options = listOf("30°", "45°", "60°", "76°"),
                    correctIndex = 1,
                    explanation = "Using R / H = 4 cot θ. Setting R = 4H gives cot θ = 1, therefore θ = 45°."
                ),
                QuizQuestion(
                    id = "q4",
                    prompt = "A ball is dropped from a tower of height 80 m (g = 10 m/s²). How long does it take to reach the ground?",
                    options = listOf("2 s", "4 s", "6 s", "8 s"),
                    correctIndex = 1,
                    explanation = "h = ½ g t² => 80 = 5 t² => t² = 16 => t = 4 seconds."
                ),
                QuizQuestion(
                    id = "q5",
                    prompt = "Which physical quantity remains completely constant during an ideal ground-to-ground projectile motion?",
                    options = listOf("Kinetic Energy", "Speed", "Acceleration", "Vertical Velocity"),
                    correctIndex = 2,
                    explanation = "Gravity acts downward constantly, so acceleration a = -g ĵ remains constant in both magnitude and direction."
                )
            )
        ),
        MockTest(
            id = "test_neet_cardiac",
            title = "Human Physiology: Heart & ECG NCERT Drill",
            track = PlatformTrack.PW,
            subject = "Biology",
            examLabel = "NEET UG Pattern (+4 / -1)",
            durationMinutes = 8,
            marksPerCorrect = 4,
            negativeMarks = 1,
            questions = listOf(
                QuizQuestion(
                    id = "nb1",
                    prompt = "In a standard ECG, what does the QRS complex represent?",
                    options = listOf(
                        "Depolarization of the atria",
                        "Repolarization of the ventricles",
                        "Depolarization of the ventricles",
                        "Joint diastole relaxation"
                    ),
                    correctIndex = 2,
                    explanation = "The QRS complex represents depolarization of the ventricles, which initiates ventricular contraction (systole)."
                ),
                QuizQuestion(
                    id = "nb2",
                    prompt = "What is the approximate cardiac output of a healthy adult at rest with stroke volume 70 mL and 72 beats/min?",
                    options = listOf("3.5 L/min", "5.0 L/min", "7.2 L/min", "2.4 L/min"),
                    correctIndex = 1,
                    explanation = "Cardiac output = Stroke Volume × Heart Rate = 70 mL × 72 ≈ 5040 mL ≈ 5 Litres/minute."
                ),
                QuizQuestion(
                    id = "nb3",
                    prompt = "The first heart sound 'Lubb' is associated with the closure of:",
                    options = listOf(
                        "Semilunar valves",
                        "Tricuspid and bicuspid (AV) valves",
                        "Eustachian valve",
                        "Sinus venosus"
                    ),
                    correctIndex = 1,
                    explanation = "The first heart sound (Lubb) occurs at the start of ventricular systole due to closure of the tricuspid and bicuspid valves."
                ),
                QuizQuestion(
                    id = "nb4",
                    prompt = "Which node is known as the natural pacemaker of the human heart?",
                    options = listOf("AV Node", "Purkinje Fibres", "SA Node", "Bundle of His"),
                    correctIndex = 2,
                    explanation = "The Sino-Atrial (SA) node generates the maximum number of action potentials (70–75/min) and sets the rhythmic contraction."
                ),
                QuizQuestion(
                    id = "nb5",
                    prompt = "What is the total duration of one complete cardiac cycle in humans?",
                    options = listOf("0.4 sec", "0.8 sec", "1.2 sec", "1.6 sec"),
                    correctIndex = 1,
                    explanation = "With 75 beats/min, 60 / 75 = 0.8 seconds per cardiac cycle."
                )
            )
        ),
        MockTest(
            id = "test_nt_carbon",
            title = "Class 10 Carbon & Compounds Board PYQ",
            track = PlatformTrack.NEXT_TOPPERS,
            subject = "Science",
            examLabel = "CBSE Class 10 (+1 / 0)",
            durationMinutes = 8,
            marksPerCorrect = 1,
            negativeMarks = 0,
            questions = listOf(
                QuizQuestion(
                    id = "ntc1",
                    prompt = "Adjacent members of a homologous series differ in molecular mass by:",
                    options = listOf("12 u", "14 u", "16 u", "28 u"),
                    correctIndex = 1,
                    explanation = "Each successive member differs by a -CH₂- group: 12 + 2(1) = 14 u."
                ),
                QuizQuestion(
                    id = "ntc2",
                    prompt = "What is the IUPAC name of CH₃-CH₂-CHO?",
                    options = listOf("Propanone", "Propanal", "Propanoic acid", "Propanol"),
                    correctIndex = 1,
                    explanation = "3-carbon chain (Prop) with an aldehyde group (-CHO -> -al) gives Propanal."
                ),
                QuizQuestion(
                    id = "ntc3",
                    prompt = "Which allotrope of carbon conducts electricity due to free delocalized electrons?",
                    options = listOf("Diamond", "Graphite", "Buckminsterfullerene", "Coal"),
                    correctIndex = 1,
                    explanation = "In graphite, each carbon bonds to 3 others, leaving 1 free valence electron per atom to conduct electricity."
                ),
                QuizQuestion(
                    id = "ntc4",
                    prompt = "Heating ethanol at 443 K with excess concentrated H₂SO₄ produces:",
                    options = listOf("Ethane", "Ethene", "Ethanoic acid", "Ethyne"),
                    correctIndex = 1,
                    explanation = "Conc. H₂SO₄ acts as a dehydrating agent, removing H₂O from ethanol to form ethene (CH₂=CH₂)."
                ),
                QuizQuestion(
                    id = "ntc5",
                    prompt = "How many covalent bonds are present in a molecule of ethane (C₂H₆)?",
                    options = listOf("5", "6", "7", "8"),
                    correctIndex = 2,
                    explanation = "Ethane has 1 C-C single bond and 6 C-H single bonds, making a total of 7 covalent bonds."
                )
            )
        ),
        MockTest(
            id = "test_nt_trigo",
            title = "Class 10 Trigonometry Board Sprint",
            track = PlatformTrack.NEXT_TOPPERS,
            subject = "Maths",
            examLabel = "CBSE Class 10 (+1 / 0)",
            durationMinutes = 8,
            marksPerCorrect = 1,
            negativeMarks = 0,
            questions = listOf(
                QuizQuestion(
                    id = "ntm1",
                    prompt = "The value of 9 sec²A - 9 tan²A is:",
                    options = listOf("1", "9", "8", "0"),
                    correctIndex = 1,
                    explanation = "9(sec²A - tan²A) = 9(1) = 9 using the identity 1 + tan²A = sec²A."
                ),
                QuizQuestion(
                    id = "ntm2",
                    prompt = "If sin A = 3/5, then cos A (for acute angle A) equals:",
                    options = listOf("4/5", "3/4", "5/4", "2/5"),
                    correctIndex = 0,
                    explanation = "Using 3-4-5 Pythagorean triplet or sin²A + cos²A = 1 => cos A = √(1 - 9/25) = 4/5."
                ),
                QuizQuestion(
                    id = "ntm3",
                    prompt = "If a tower 30 m high casts a shadow 10√3 m long on the ground, what is the Sun's angle of elevation?",
                    options = listOf("30°", "45°", "60°", "90°"),
                    correctIndex = 2,
                    explanation = "tan θ = 30 / (10√3) = 3 / √3 = √3 => θ = 60°."
                ),
                QuizQuestion(
                    id = "ntm4",
                    prompt = "Evaluate: (2 tan 30°) / (1 + tan² 30°)",
                    options = listOf("sin 60°", "cos 60°", "tan 60°", "sin 30°"),
                    correctIndex = 0,
                    explanation = "tan 30° = 1/√3. (2/√3) / (1 + 1/3) = (2/√3) / (4/3) = √3 / 2 = sin 60°."
                ),
                QuizQuestion(
                    id = "ntm5",
                    prompt = "If sin(A - B) = 1/2 and cos(A + B) = 1/2 for acute angles A > B, then A is:",
                    options = listOf("15°", "30°", "45°", "60°"),
                    correctIndex = 2,
                    explanation = "A - B = 30° and A + B = 60°. Adding gives 2A = 90° => A = 45°."
                )
            )
        )
    )

    fun findBatch(batchId: String): BatchCourse? = batches.firstOrNull { it.id == batchId }

    fun findLecture(batchId: String, lectureId: String): LectureItem? =
        findBatch(batchId)?.lectures?.firstOrNull { it.id == lectureId }

    fun findTest(testId: String): MockTest? = mockTests.firstOrNull { it.id == testId }
}
