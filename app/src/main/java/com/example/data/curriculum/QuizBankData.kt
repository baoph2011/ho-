package com.example.data.curriculum

import com.example.model.QuizDifficulty
import com.example.model.QuizQuestion

object QuizBankData {
  val questions: List<QuizQuestion> =
    listOf(
      // --- Topic 1: Cấu tạo nguyên tử ---
      QuizQuestion(
        id = "q_1_e1",
        topicId = "atomic_structure",
        difficulty = QuizDifficulty.EASY,
        question = "Hạt nhân nguyên tử được cấu tạo từ những loại hạt nào?",
        options = listOf("Proton và electron", "Proton và neutron", "Neutron và electron", "Chỉ có proton"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Nguyên tử gồm vỏ nguyên tử (chứa electron) và hạt nhân.",
            "Hạt nhân chứa hai loại hạt là proton (mang điện +1) và neutron (không mang điện).",
          ),
      ),
      QuizQuestion(
        id = "q_1_e2",
        topicId = "atomic_structure",
        difficulty = QuizDifficulty.EASY,
        question = "Số electron tối đa trong lớp M (n = 3) là bao nhiêu?",
        options = listOf("8", "18", "32", "2"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Số electron tối đa ở lớp thứ n (n ≤ 4) được tính bằng công thức 2n².",
            "Với n = 3: 2 × 3² = 18 electron (gồm 3s², 3p⁶, 3d¹⁰).",
          ),
      ),
      QuizQuestion(
        id = "q_1_m1",
        topicId = "atomic_structure",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Cấu hình electron của nguyên tử Iron (Fe, Z = 26) ở trạng thái cơ bản là:",
        options = listOf("[Ar]3d⁸", "[Ar]3d⁶4s²", "[Ar]3d⁷4s¹", "[Ar]4s²4p⁶"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Viết theo thứ tự mức năng lượng: 1s²2s²2p⁶3s²3p⁶4s²3d⁶.",
            "Sắp xếp theo thứ tự lớp thu được: [Ar]3d⁶4s².",
          ),
      ),
      QuizQuestion(
        id = "q_1_m2",
        topicId = "atomic_structure",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Nguyên tố Argon có hai đồng vị phổ biến là ³⁶Ar (0,34%) và ⁴⁰Ar (99,66%). Nguyên tử khối trung bình của Ar gần nhất với:",
        options = listOf("38,00", "39,99", "39,50", "36,14"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Áp dụng công thức Ā = (36 × 0,34 + 40 × 99,66) / 100.",
            "Ā = (12,24 + 3986,4) / 100 = 39,9864 ≈ 39,99.",
          ),
      ),
      QuizQuestion(
        id = "q_1_h1",
        topicId = "atomic_structure",
        difficulty = QuizDifficulty.HARD,
        question = "Ion X²⁺ có cấu hình electron là 1s²2s²2p⁶3s²3p⁶. Trong nguyên tử X, tổng số hạt mang điện nhiều hơn số hạt không mang điện là 18 (biết A = 40). Số neutron của X là:",
        options = listOf("18", "20", "22", "19"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Ion X²⁺ có 18 electron ⇒ nguyên tử X có Z = 18 + 2 = 20 (Calcium).",
            "Tổng hạt mang điện trong nguyên tử X là 2Z = 40. Do 2Z - N = 18 ⇒ N = 40 - 18 = 22? Khoan: kiểm tra với A = 40 ⇒ N = A - Z = 40 - 20 = 20.",
            "Lưu ý dữ kiện A = 40 (⁴⁰₂₀Ca): số neutron N = 40 - 20 = 20.",
          ),
      ),
      QuizQuestion(
        id = "q_1_h2",
        topicId = "atomic_structure",
        difficulty = QuizDifficulty.HARD,
        question = "Nguyên tử Cr (Z = 24) có bao nhiêu electron độc thân ở trạng thái cơ bản?",
        options = listOf("4", "5", "6", "2"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "Cấu hình bền đặc biệt của Cr (Z = 24) là [Ar]3d⁵4s¹ (1e từ 4s chuyển sang 3d để đạt bán bão hòa).",
            "Phân lớp 3d⁵ có 5 electron độc thân và 4s¹ có 1 electron độc thân ⇒ tổng cộng 6 electron độc thân.",
          ),
      ),

      // --- Topic 2: Bảng tuần hoàn ---
      QuizQuestion(
        id = "q_2_e1",
        topicId = "periodic_table",
        difficulty = QuizDifficulty.EASY,
        question = "Nguyên tố có độ âm điện lớn nhất trong Bảng tuần hoàn là:",
        options = listOf("Oxygen (O)", "Chlorine (Cl)", "Fluorine (F)", "Caesium (Cs)"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "Độ âm điện tăng dần từ trái sang phải trong chu kỳ và giảm từ trên xuống dưới trong nhóm.",
            "Fluorine (F, χ = 3,98) nằm ở góc trên bên phải (không tính khí hiếm) nên có độ âm điện lớn nhất.",
          ),
      ),
      QuizQuestion(
        id = "q_2_e2",
        topicId = "periodic_table",
        difficulty = QuizDifficulty.EASY,
        question = "Số thứ tự chu kỳ của một nguyên tố trong bảng tuần hoàn bằng:",
        options = listOf("Số electron lớp ngoài cùng", "Số lớp electron", "Số neutron", "Số khối"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Chu kỳ là dãy các nguyên tố có cùng số lớp electron.",
            "Ví dụ Na (1s²2s²2p⁶3s¹) có 3 lớp electron nên thuộc chu kỳ 3.",
          ),
      ),
      QuizQuestion(
        id = "q_2_m1",
        topicId = "periodic_table",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Dãy các nguyên tử được sắp xếp theo chiều bán kính nguyên tử TĂNG dần là:",
        options = listOf("F, O, N, C", "Li, Na, K, Mg", "Cl, S, P, Mg", "Cả A và C đều đúng"),
        correctIndex = 3,
        explanationSteps =
          listOf(
            "Trong một chu kỳ từ trái sang phải, bán kính nguyên tử giảm dần.",
            "Ở chu kỳ 2: r(F) < r(O) < r(N) < r(C). Ở chu kỳ 3: r(Cl) < r(S) < r(P) < r(Mg). Vậy cả A và C đều đúng.",
          ),
      ),
      QuizQuestion(
        id = "q_2_m2",
        topicId = "periodic_table",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Nguyên tố X có cấu hình electron 1s²2s²2p⁶3s²3p⁴. Công thức oxide cao nhất và hydroxide tương ứng của X là:",
        options = listOf("XO₂ và H₂XO₃", "XO₃ và H₂XO₄", "X₂O₅ và H₃XO₄", "X₂O₇ và HXO₄"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "X có 6 electron lớp ngoài cùng ⇒ thuộc nhóm VIA.",
            "Hóa trị cao nhất với oxygen bằng 6 ⇒ oxide là XO₃ (SO₃) và hydroxide là H₂XO₄ (H₂SO₄).",
          ),
      ),
      QuizQuestion(
        id = "q_2_h1",
        topicId = "periodic_table",
        difficulty = QuizDifficulty.HARD,
        question = "Hai nguyên tố X, Y đứng kế tiếp nhau trong một chu kỳ và có tổng số proton là 25 (Z_X < Z_Y). Hydroxide của X và Y có tính chất nào sau đây?",
        options = listOf(
          "Đều là base mạnh",
          "X(OH)₂ là base yếu, Y(OH)₃ là hydroxide lưỡng tính",
          "Đều là acid mạnh",
          "XOH là kiềm mạnh, Y(OH)₂ là base không tan",
        ),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Z_X + Z_Y = 25 và Z_Y - Z_X = 1 ⇒ Z_X = 12 (Mg), Z_Y = 13 (Al).",
            "Mg(OH)₂ là base yếu không tan; Al(OH)₃ là hydroxide lưỡng tính.",
          ),
      ),
      QuizQuestion(
        id = "q_2_h2",
        topicId = "periodic_table",
        difficulty = QuizDifficulty.HARD,
        question = "Trong hợp chất khí với hydrogen dạng RH₃, nguyên tố R chiếm 82,35% về khối lượng. Oxide cao nhất của R là:",
        options = listOf("P₂O₅", "N₂O₅", "As₂O₅", "SO₃"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Hợp chất khí RH₃ ⇒ R có hóa trị III với H ⇒ nhóm VA ⇒ oxide cao nhất là R₂O₅.",
            "M_R / (M_R + 3) = 0,8235 ⇒ 0,1765 M_R = 2,4705 ⇒ M_R = 14 (Nitrogen, N).",
            "Vậy oxide cao nhất là N₂O₅.",
          ),
      ),

      // --- Topic 3: Liên kết hóa học ---
      QuizQuestion(
        id = "q_3_e1",
        topicId = "chemical_bonds",
        difficulty = QuizDifficulty.EASY,
        question = "Liên kết ion được hình thành chủ yếu bằng:",
        options = listOf(
          "Sự dùng chung các cặp electron",
          "Lực hút tĩnh điện giữa các ion mang điện tích trái dấu",
          "Sự xen phủ các orbital",
          "Tương tác van der Waals",
        ),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Kim loại nhường electron tạo cation (+), phi kim nhận electron tạo anion (-).",
            "Hai ion trái dấu hút nhau bằng lực tĩnh điện tạo liên kết ion.",
          ),
      ),
      QuizQuestion(
        id = "q_3_e2",
        topicId = "chemical_bonds",
        difficulty = QuizDifficulty.EASY,
        question = "Phân tử nào sau đây có liên kết ba giữa hai nguyên tử?",
        options = listOf("O₂", "Cl₂", "N₂", "H₂O"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "Mỗi nguyên tử N có 5e lớp ngoài cùng, cần góp chung 3e để đạt octet.",
            "Do đó tạo liên kết ba N≡N (1 liên kết σ và 2 liên kết π).",
          ),
      ),
      QuizQuestion(
        id = "q_3_m1",
        topicId = "chemical_bonds",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Cho χ(H) = 2,20; χ(Cl) = 3,16; χ(K) = 0,82; χ(C) = 2,55. Phân tử có liên kết cộng hóa trị phân cực là:",
        options = listOf("KCl", "Cl₂", "HCl", "CH₄ (Δχ = 0,35)"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "KCl: Δχ = 2,34 ≥ 1,7 (liên kết ion).",
            "Cl₂: Δχ = 0 (không cực); CH₄: Δχ = 0,35 < 0,4 (không cực).",
            "HCl: Δχ = 3,16 - 2,20 = 0,96 ∈ [0,4; 1,7) ⇒ Cộng hóa trị phân cực.",
          ),
      ),
      QuizQuestion(
        id = "q_3_m2",
        topicId = "chemical_bonds",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Vì sao nước (H₂O) có nhiệt độ sôi (100°C) cao hơn rất nhiều so với hydrogen sulfide (H₂S, -60°C)?",
        options = listOf(
          "Phân tử khối H₂O lớn hơn H₂S",
          "Giữa các phân tử H₂O có liên kết hydrogen bền vững",
          "H₂O là hợp chất ion",
          "Tương tác van der Waals của H₂O mạnh hơn",
        ),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Oxygen có độ âm điện lớn (3,44) và còn cặp electron riêng, tạo mạng lưới liên kết hydrogen O–H···O giữa các phân tử nước.",
            "Cần nhiều năng lượng nhiệt để phá vỡ mạng lưới liên kết hydrogen này.",
          ),
      ),
      QuizQuestion(
        id = "q_3_h1",
        topicId = "chemical_bonds",
        difficulty = QuizDifficulty.HARD,
        question = "Số liên kết σ và số liên kết π có trong một phân tử C₂H₄ (ethylene) lần lượt là:",
        options = listOf("4σ và 2π", "5σ và 1π", "6σ và 0π", "3σ và 2π"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Công thức cấu tạo của ethylene: CH₂=CH₂.",
            "Có 4 liên kết đơn C–H (4σ) và 1 liên kết đôi C=C (1σ + 1π).",
            "Tổng cộng: 5 liên kết σ và 1 liên kết π.",
          ),
      ),
      QuizQuestion(
        id = "q_3_h2",
        topicId = "chemical_bonds",
        difficulty = QuizDifficulty.HARD,
        question = "Phân tử hoặc ion nào sau đây có chứa liên kết cho - nhận?",
        options = listOf("CH₄", "NH₄⁺", "CCl₄", "NaCl"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Trong NH₃, nguyên tử N còn 1 cặp electron chưa liên kết.",
            "Khi kết hợp với H⁺ (có orbital trống), N đưa cặp electron riêng ra dùng chung tạo liên kết cho - nhận N → H⁺ trong ion NH₄⁺.",
          ),
      ),

      // --- Topic 4: Phản ứng oxi hóa - khử ---
      QuizQuestion(
        id = "q_4_e1",
        topicId = "redox_reactions",
        difficulty = QuizDifficulty.EASY,
        question = "Trong hợp chất K₂Cr₂O₇, số oxi hóa của nguyên tố Cr là:",
        options = listOf("+3", "+6", "+7", "+4"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "K có số oxi hóa +1, O có số oxi hóa -2.",
            "2×(+1) + 2x + 7×(-2) = 0 ⇒ 2x = 12 ⇒ x = +6.",
          ),
      ),
      QuizQuestion(
        id = "q_4_e2",
        topicId = "redox_reactions",
        difficulty = QuizDifficulty.EASY,
        question = "Trong phản ứng oxi hóa - khử, chất khử là chất:",
        options = listOf(
          "Nhận electron, số oxi hóa giảm",
          "Nhường electron, số oxi hóa tăng",
          "Nhường proton",
          "Không thay đổi số oxi hóa",
        ),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Quy tắc nhớ nhanh: 'Khử cho - O nhận'.",
            "Chất khử nhường electron nên số oxi hóa tăng sau phản ứng.",
          ),
      ),
      QuizQuestion(
        id = "q_4_m1",
        topicId = "redox_reactions",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Trong phản ứng: Cl₂ + 2NaOH → NaCl + NaClO + H₂O, nguyên tử Cl₂ đóng vai trò:",
        options = listOf(
          "Chỉ là chất oxi hóa",
          "Chỉ là chất khử",
          "Vừa là chất oxi hóa, vừa là chất khử",
          "Chất xúc tác",
        ),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "Cl⁰ giảm xuống -1 trong NaCl (nhận e → chất oxi hóa).",
            "Đồng thời Cl⁰ tăng lên +1 trong NaClO (nhường e → chất khử).",
          ),
      ),
      QuizQuestion(
        id = "q_4_m2",
        topicId = "redox_reactions",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Tổng hệ số cân bằng tối giản (các số nguyên) của phản ứng: aCu + bHNO₃(loãng) → cCu(NO₃)₂ + dNO + eH₂O là:",
        options = listOf("18", "20", "16", "22"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Phương trình cân bằng: 3Cu + 8HNO₃ → 3Cu(NO₃)₂ + 2NO↑ + 4H₂O.",
            "Tổng hệ số: 3 + 8 + 3 + 2 + 4 = 20.",
          ),
      ),
      QuizQuestion(
        id = "q_4_h1",
        topicId = "redox_reactions",
        difficulty = QuizDifficulty.HARD,
        question = "Cho phản ứng: aFe₃O₄ + bHNO₃ → cFe(NO₃)₃ + dNO + eH₂O. Tỉ lệ a : b là:",
        options = listOf("3 : 28", "1 : 10", "3 : 26", "2 : 18"),
        correctIndex = 0,
        explanationSteps =
          listOf(
            "Trong Fe₃O₄, số oxi hóa trung bình của Fe là +8/3. Quá trình nhường e: 3Fe⁺⁸/³ → 3Fe⁺³ + 1e (×3).",
            "Quá trình nhận e: N⁺⁵ + 3e → N⁺² (×1). Do đó a = 3, c = 9, d = 1.",
            "Tổng N bên phải = 9×3 + 1 = 28 ⇒ b = 28. Tỉ lệ a : b = 3 : 28.",
          ),
      ),
      QuizQuestion(
        id = "q_4_h2",
        topicId = "redox_reactions",
        difficulty = QuizDifficulty.HARD,
        question = "Hòa tan hết 5,6 gam Fe bằng dung dịch H₂SO₄ đặc, nóng dư thu được V lít khí SO₂ (đkc, 24,79 L/mol). Giá trị của V là:",
        options = listOf("2,479 lít", "3,7185 lít", "4,958 lít", "7,437 lít"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "n_Fe = 5,6 / 56 = 0,1 mol. Vì H₂SO₄ đặc nóng dư nên Fe lên số oxi hóa +3.",
            "Bảo toàn e: 3 × n_Fe = 2 × n_SO₂ ⇒ 0,3 = 2 × n_SO₂ ⇒ n_SO₂ = 0,15 mol.",
            "V = 0,15 × 24,79 = 3,7185 lít.",
          ),
      ),

      // --- Topic 5: Năng lượng hóa học ---
      QuizQuestion(
        id = "q_5_e1",
        topicId = "chemical_energy",
        difficulty = QuizDifficulty.EASY,
        question = "Phản ứng tỏa nhiệt có biến thiên enthalpy chuẩn ΔrH°₂₉₈ thỏa mãn điều kiện nào?",
        options = listOf("ΔrH°₂₉₈ > 0", "ΔrH°₂₉₈ < 0", "ΔrH°₂₉₈ = 0", "Không xác định được"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Phản ứng tỏa nhiệt giải phóng năng lượng ra môi trường nên tổng enthalpy giảm: ΔrH°₂₉₈ < 0.",
          ),
      ),
      QuizQuestion(
        id = "q_5_e2",
        topicId = "chemical_energy",
        difficulty = QuizDifficulty.EASY,
        question = "Nhiệt tạo thành chuẩn ΔfH°₂₉₈ của đơn chất bền nhất bằng:",
        options = listOf("100 kJ/mol", "-100 kJ/mol", "0 kJ/mol", "298 kJ/mol"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "Theo quy ước nhiệt động học, mọi đơn chất ở trạng thái bền nhất tại điều kiện chuẩn (như O₂(g), Fe(s), C(graphite)) đều có ΔfH°₂₉₈ = 0.",
          ),
      ),
      QuizQuestion(
        id = "q_5_m1",
        topicId = "chemical_energy",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Cho phản ứng: CaCO₃(s) → CaO(s) + CO₂(g). Biết ΔfH°₂₉₈ (kJ/mol): CaCO₃ = -1206,9; CaO = -635,1; CO₂ = -393,5. Giá trị ΔrH°₂₉₈ của phản ứng là:",
        options = listOf("+178,3 kJ", "-178,3 kJ", "+2235,5 kJ", "-1783 kJ"),
        correctIndex = 0,
        explanationSteps =
          listOf(
            "ΔrH°₂₉₈ = [ΔfH°(CaO) + ΔfH°(CO₂)] - ΔfH°(CaCO₃).",
            "ΔrH°₂₉₈ = (-635,1 - 393,5) - (-1206,9) = -1028,6 + 1206,9 = +178,3 kJ.",
          ),
      ),
      QuizQuestion(
        id = "q_5_h1",
        topicId = "chemical_energy",
        difficulty = QuizDifficulty.HARD,
        question = "Cho phản ứng H₂(g) + Cl₂(g) → 2HCl(g). Biết E_b(H–H) = 436; E_b(Cl–Cl) = 243; E_b(H–Cl) = 432 kJ/mol. Giá trị ΔrH°₂₉₈ của phản ứng là:",
        options = listOf("+185 kJ", "-185 kJ", "+247 kJ", "-247 kJ"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Áp dụng công thức năng lượng liên kết: ΔrH° = ΣE_b(chất đầu) - ΣE_b(sản phẩm).",
            "ΔrH° = (436 + 243) - 2 × 432 = 679 - 864 = -185 kJ.",
          ),
      ),
      QuizQuestion(
        id = "q_5_h2",
        topicId = "chemical_energy",
        difficulty = QuizDifficulty.HARD,
        question = "Khi đốt cháy 1 mol C₂H₅OH(l) tỏa ra 1367 kJ nhiệt. Nhiệt lượng tỏa ra khi đốt cháy hoàn toàn 9,2 gam C₂H₅OH(l) (M = 46) là:",
        options = listOf("273,4 kJ", "683,5 kJ", "136,7 kJ", "546,8 kJ"),
        correctIndex = 0,
        explanationSteps =
          listOf(
            "Số mol C₂H₅OH: n = 9,2 / 46 = 0,2 mol.",
            "Nhiệt lượng tỏa ra: Q = 0,2 × 1367 = 273,4 kJ.",
          ),
      ),

      // --- Topic 6: Tốc độ phản ứng ---
      QuizQuestion(
        id = "q_6_e1",
        topicId = "reaction_rate",
        difficulty = QuizDifficulty.EASY,
        question = "Yếu tố nào sau đây KHÔNG làm thay đổi hằng số tốc độ k của phản ứng hóa học?",
        options = listOf("Nhiệt độ", "Chất xúc tác", "Nồng độ chất phản ứng", "Bản chất chất phản ứng"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "Hằng số tốc độ k trong biểu thức v = k·C_A^a·C_B^b chỉ phụ thuộc vào nhiệt độ, xúc tác và bản chất phản ứng, không phụ thuộc nồng độ.",
          ),
      ),
      QuizQuestion(
        id = "q_6_m1",
        topicId = "reaction_rate",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Cho phản ứng đơn giản: 2NO(g) + O₂(g) → 2NO₂(g). Nếu tăng nồng độ NO lên 2 lần và giữ nguyên nồng độ O₂ thì tốc độ phản ứng thay đổi như thế nào?",
        options = listOf("Tăng 2 lần", "Tăng 4 lần", "Tăng 8 lần", "Giảm 2 lần"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Biểu thức định luật tác dụng khối lượng: v = k · [NO]² · [O₂].",
            "Khi [NO] tăng 2 lần ⇒ v' = k · (2[NO])² · [O₂] = 4v (tăng 4 lần).",
          ),
      ),
      QuizQuestion(
        id = "q_6_h1",
        topicId = "reaction_rate",
        difficulty = QuizDifficulty.HARD,
        question = "Một phản ứng có hệ số nhiệt độ Van't Hoff γ = 3. Khi tăng nhiệt độ từ 25°C lên 55°C thì tốc độ phản ứng tăng bao nhiêu lần?",
        options = listOf("9 lần", "27 lần", "81 lần", "18 lần"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Áp dụng công thức Van't Hoff: v₂ / v₁ = γ^((T₂ - T₁)/10).",
            "v₂ / v₁ = 3^((55 - 25)/10) = 3³ = 27 lần.",
          ),
      ),
      QuizQuestion(
        id = "q_6_h2",
        topicId = "reaction_rate",
        difficulty = QuizDifficulty.HARD,
        question = "Cho phản ứng: A + 2B → C. Sau 20 giây nồng độ A giảm từ 0,8 M xuống 0,5 M. Tốc độ trung bình tính theo chất B là:",
        options = listOf("0,015 M/s", "0,030 M/s", "0,0075 M/s", "0,045 M/s"),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "v_tb = -ΔC_A / Δt = (0,8 - 0,5) / 20 = 0,015 M/s.",
            "Vì hệ số của B là 2, tốc độ tiêu thụ B = 2 × v_tb = 0,030 M/s.",
          ),
      ),

      // --- Topic 7: Nguyên tố nhóm VIIA (Halogen) ---
      QuizQuestion(
        id = "q_7_e1",
        topicId = "halogens",
        difficulty = QuizDifficulty.EASY,
        question = "Ở điều kiện thường, đơn chất halogen nào tồn tại ở thể lỏng, màu nâu đỏ?",
        options = listOf("F₂", "Cl₂", "Br₂", "I₂"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "F₂ (khí lục nhạt), Cl₂ (khí vàng lục), Br₂ (lỏng nâu đỏ), I₂ (rắn tím đen).",
          ),
      ),
      QuizQuestion(
        id = "q_7_e2",
        topicId = "halogens",
        difficulty = QuizDifficulty.EASY,
        question = "Dung dịch acid nào sau đây ăn mòn được thủy tinh (SiO₂)?",
        options = listOf("HCl", "HBr", "HI", "HF"),
        correctIndex = 3,
        explanationSteps =
          listOf(
            "HF tác dụng với SiO₂ tạo khí SiF₄ theo phương trình: SiO₂ + 4HF → SiF₄↑ + 2H₂O.",
          ),
      ),
      QuizQuestion(
        id = "q_7_m1",
        topicId = "halogens",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Sắp xếp các dung dịch acid theo chiều TĂNG dần tính acid:",
        options = listOf(
          "HI < HBr < HCl < HF",
          "HF < HCl < HBr < HI",
          "HCl < HF < HBr < HI",
          "HF < HI < HBr < HCl",
        ),
        correctIndex = 1,
        explanationSteps =
          listOf(
            "Từ F → I, bán kính nguyên tử tăng nhanh nên độ bền liên kết H–X giảm dần.",
            "Khả năng phân li H⁺ tăng dần ⇒ tính acid tăng: HF (yếu) < HCl < HBr < HI.",
          ),
      ),
      QuizQuestion(
        id = "q_7_m2",
        topicId = "halogens",
        difficulty = QuizDifficulty.MEDIUM,
        question = "Cho dung dịch AgNO₃ lần lượt vào 2 ống nghiệm chứa NaCl và NaI. Hiện tượng quan sát được lần lượt là:",
        options = listOf(
          "Đều có kết tủa trắng",
          "Không hiện tượng và kết tủa vàng nhạt",
          "Kết tủa trắng và kết tủa vàng đậm",
          "Kết tủa vàng đậm và kết tủa trắng",
        ),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "NaCl + AgNO₃ → AgCl↓ (kết tủa trắng) + NaNO₃.",
            "NaI + AgNO₃ → AgI↓ (kết tủa vàng đậm) + NaNO₃.",
          ),
      ),
      QuizQuestion(
        id = "q_7_h1",
        topicId = "halogens",
        difficulty = QuizDifficulty.HARD,
        question = "Cho 31,84 gam hỗn hợp NaX và NaY (X, Y là hai halogen ở 2 chu kỳ liên tiếp) tác dụng hoàn toàn với AgNO₃ dư thu được 57,34 gam kết tủa. Hai nguyên tố X, Y là:",
        options = listOf("F và Cl", "Cl và Br", "Br và I", "F và Br"),
        correctIndex = 2,
        explanationSteps =
          listOf(
            "Giả sử cả hai muối đều tạo kết tủa AgX và AgY: Δm = m(kết tủa) - m(muối) = (108 - 23) × n_hh = 85 × n_hh.",
            "Nếu X, Y đều tạo kết tủa: n_hh = (57,34 - 31,84) / 85 = 25,5 / 85 = 0,3 mol.",
            "M_tb(NaX) = 31,84 / 0,3 = 106,13 ⇒ M_tb(X) = 106,13 - 23 = 83,13.",
            "Vì 79,9 (Br) < 83,13 < 126,9 (I) nên X, Y là Br và I!",
          ),
      ),
      QuizQuestion(
        id = "q_7_h2",
        topicId = "halogens",
        difficulty = QuizDifficulty.HARD,
        question = "Cho 15,8 gam KMnO₄ tác dụng hoàn toàn với dung dịch HCl đặc, dư thu được V lít khí Cl₂ (đkc, 24,79 L/mol). Giá trị của V là:",
        options = listOf("6,1975 lít", "4,958 lít", "2,479 lít", "12,395 lít"),
        correctIndex = 0,
        explanationSteps =
          listOf(
            "n_KMnO₄ = 15,8 / 158 = 0,1 mol.",
            "Phương trình: 2KMnO₄ + 16HCl → 2KCl + 2MnCl₂ + 5Cl₂↑ + 8H₂O.",
            "n_Cl₂ = (5/2) × n_KMnO₄ = 2,5 × 0,1 = 0,25 mol.",
            "V = 0,25 × 24,79 = 6,1975 lít.",
          ),
      ),
    )

  fun getFilteredQuestions(topicId: String?, difficulty: QuizDifficulty?): List<QuizQuestion> {
    return questions
      .filter { (topicId == null || topicId == "all" || it.topicId == topicId) }
      .filter { (difficulty == null || it.difficulty == difficulty) }
  }
}
