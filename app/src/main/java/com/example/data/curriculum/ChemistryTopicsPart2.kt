package com.example.data.curriculum

import com.example.model.ChemEquation
import com.example.model.ChemExercise
import com.example.model.ChemTopic
import com.example.model.QuizDifficulty
import com.example.model.SolutionStep
import com.example.model.TheorySection

internal val topic5ChemicalEnergy =
  ChemTopic(
    id = "chemical_energy",
    chapterNumber = 5,
    title = "Năng lượng hóa học",
    subtitle = "Phản ứng tỏa/thu nhiệt & biến thiên enthalpy chuẩn",
    accentColorHex = 0xFF059669,
    keyTakeaways =
      listOf(
        "ΔrH°₂₉₈ < 0: Phản ứng tỏa nhiệt (giải phóng nhiệt ra môi trường, diễn ra thuận lợi hơn).",
        "ΔrH°₂₉₈ > 0: Phản ứng thu nhiệt (hấp thụ nhiệt từ môi trường).",
        "Theo nhiệt tạo thành chuẩn: ΔrH°₂₉₈ = Σ ΔfH°₂₉₈(sản phẩm) - Σ ΔfH°₂₉₈(chất đầu).",
        "Theo năng lượng liên kết: ΔrH°₂₉₈ = Σ E_b(chất đầu) - Σ E_b(sản phẩm).",
      ),
    theorySections =
      listOf(
        TheorySection(
          title = "1. Phản ứng tỏa nhiệt & thu nhiệt",
          points =
            listOf(
              "Phản ứng tỏa nhiệt (ΔrH < 0): Tổng năng lượng chất đầu lớn hơn sản phẩm (ví dụ: đốt cháy nhiên liệu, phản ứng trung hòa acid – base).",
              "Phản ứng thu nhiệt (ΔrH > 0): Cần cung cấp nhiệt liên tục để phản ứng xảy ra (ví dụ: nung đá vôi CaCO₃ → CaO + CO₂).",
              "Điều kiện chuẩn (298K = 25°C, áp suất 1 bar cho chất khí, 1M cho chất tan). Nhiệt tạo thành chuẩn của đơn chất bền nhất bằng 0 (ΔfH°₂₉₈ = 0).",
            ),
        ),
        TheorySection(
          title = "2. Hai công thức tính ΔrH°₂₉₈ cực kỳ hay nhầm dấu!",
          points =
            listOf(
              "Công thức 1 (Từ nhiệt tạo thành ΔfH°): Lấy SẢN PHẨM trừ CHẤT ĐẦU (nhớ nhân hệ số cân bằng).",
              "Công thức 2 (Từ năng lượng liên kết E_b, chỉ áp dụng cho chất khí/phân tử cộng hóa trị): Lấy CHẤT ĐẦU trừ SẢN PHẨM (vì cần thu năng lượng để phá vỡ liên kết cũ).",
            ),
          keyFormula = "ΔrH° = ΣΔfH°(sp) - ΣΔfH°(cđ)   |   ΔrH° = ΣE_b(cđ) - ΣE_b(sp)",
        ),
      ),
    equations =
      listOf(
        ChemEquation(
          id = "eq_5_1",
          equation = "CH₄(g) + 2O₂(g) → CO₂(g) + 2H₂O(l)    ΔrH°₂₉₈ = -890,3 kJ",
          conditions = "Khơi mào bằng tia lửa điện",
          reactionType = "Phản ứng đốt cháy tỏa nhiệt mạnh",
          observation = "Tỏa rất nhiều nhiệt lượng và ánh sáng xanh.",
          explanation = "ΔrH° < 0 chứng tỏ phản ứng giải phóng 890,3 kJ nhiệt khi đốt 1 mol khí methane.",
        ),
        ChemEquation(
          id = "eq_5_2",
          equation = "CaCO₃(s) —t°→ CaO(s) + CO₂(g)    ΔrH°₂₉₈ = +179,2 kJ",
          conditions = "Nung ở ~900°C",
          reactionType = "Phản ứng nhiệt phân thu nhiệt",
          observation = "Cần cung cấp nhiệt liên tục để phân hủy đá vôi.",
          explanation = "ΔrH° > 0 nên phản ứng thu 179,2 kJ nhiệt cho mỗi mol CaCO₃ bị nhiệt phân.",
        ),
      ),
    exercises =
      listOf(
        ChemExercise(
          id = "ex_5_1",
          title = "Tính ΔrH°₂₉₈ theo nhiệt tạo thành chuẩn",
          difficulty = QuizDifficulty.MEDIUM,
          problemStatement =
            "Cho phản ứng nhiệt nhôm: 2Al(s) + Fe₂O₃(s) → Al₂O₃(s) + 2Fe(s). Biết ΔfH°₂₉₈ (kJ/mol) của Fe₂O₃(s) = -824,2 và Al₂O₃(s) = -1675,7. Tính ΔrH°₂₉₈ của phản ứng và cho biết phản ứng tỏa nhiệt hay thu nhiệt.",
          methodHint = "Nhớ ΔfH°₂₉₈ của đơn chất bền (Al(s), Fe(s)) bằng 0.",
          steps =
            listOf(
              SolutionStep(
                1,
                "Xác định nhiệt tạo thành của tất cả chất trong phương trình",
                "Đơn chất bền Al(s) và Fe(s) có ΔfH°₂₉₈ = 0 kJ/mol.",
                "ΔfH°(Al) = 0; ΔfH°(Fe) = 0; ΔfH°(Fe₂O₃) = -824,2; ΔfH°(Al₂O₃) = -1675,7",
              ),
              SolutionStep(
                2,
                "Áp dụng công thức sản phẩm trừ chất đầu",
                "Nhân mỗi giá trị ΔfH° với hệ số tỉ lượng trong phương trình.",
                "ΔrH°₂₉₈ = [1×(-1675,7) + 2×0] - [2×0 + 1×(-824,2)]",
              ),
              SolutionStep(
                3,
                "Tính kết quả và kết luận dấu",
                "-1675,7 + 824,2 = -851,5 kJ < 0 ⇒ Phản ứng tỏa nhiệt rất mạnh (dùng để hàn đường ray).",
                "ΔrH°₂₉₈ = -851,5 kJ (Tỏa nhiệt)",
              ),
            ),
          finalAnswer = "ΔrH°₂₉₈ = -851,5 kJ; phản ứng tỏa nhiệt mạnh.",
        ),
        ChemExercise(
          id = "ex_5_2",
          title = "Tính biến thiên enthalpy theo năng lượng liên kết (Vận dụng cao)",
          difficulty = QuizDifficulty.HARD,
          problemStatement =
            "Tính ΔrH°₂₉₈ của phản ứng tổng hợp ammonia: N₂(g) + 3H₂(g) → 2NH₃(g). Cho năng lượng liên kết (kJ/mol): E_b(N≡N) = 945; E_b(H–H) = 436; E_b(N–H) = 391.",
          methodHint = "Đếm chính xác tổng số liên kết trong từng phân tử ở cả hai vế rồi lấy CHẤT ĐẦU trừ SẢN PHẨM.",
          steps =
            listOf(
              SolutionStep(
                1,
                "Đếm số liên kết bị phá vỡ (chất đầu)",
                "1 mol N₂ có 1 liên kết N≡N; 3 mol H₂ có 3 liên kết H–H.",
                "ΣE_b(chất đầu) = 1×945 + 3×436 = 945 + 1308 = 2253 kJ",
              ),
              SolutionStep(
                2,
                "Đếm số liên kết được hình thành (sản phẩm)",
                "Mỗi phân tử NH₃ có 3 liên kết N–H. Với hệ số 2 (2 mol NH₃) sẽ có 2 × 3 = 6 liên kết N–H!",
                "ΣE_b(sản phẩm) = 2 × 3 × 391 = 6 × 391 = 2346 kJ",
              ),
              SolutionStep(
                3,
                "Áp dụng công thức ΔrH° = ΣE_b(đầu) - ΣE_b(sp)",
                "Tránh nhầm lấy sản phẩm trừ chất đầu!",
                "ΔrH°₂₉₈ = 2253 - 2346 = -93 kJ (< 0, tỏa nhiệt)",
              ),
            ),
          finalAnswer = "ΔrH°₂₉₈ = -93 kJ (Phản ứng tỏa nhiệt).",
        ),
      ),
  )

internal val topic6ReactionRate =
  ChemTopic(
    id = "reaction_rate",
    chapterNumber = 6,
    title = "Tốc độ phản ứng hóa học",
    subtitle = "Tốc độ trung bình, tác dụng khối lượng & Van't Hoff",
    accentColorHex = 0xFF0891B2,
    keyTakeaways =
      listOf(
        "Tốc độ trung bình cho aA + bB → cC + dD: v_tb = -ΔC_A/(a·Δt) = ΔC_C/(c·Δt).",
        "Định luật tác dụng khối lượng (phản ứng đơn giản): v = k · [A]^a · [B]^b (không đưa chất rắn vào biểu thức!).",
        "5 yếu tố ảnh hưởng: Nồng độ, Áp suất (chất khí), Nhiệt độ, Diện tích bề mặt, Chất xúc tác.",
        "Quy tắc Van't Hoff: v₂ / v₁ = γ^((T₂ - T₁)/10).",
      ),
    theorySections =
      listOf(
        TheorySection(
          title = "1. Tốc độ phản ứng & Định luật tác dụng khối lượng",
          points =
            listOf(
              "Tốc độ phản ứng đặc trưng cho sự nhanh hay chậm của phản ứng hóa học, đo bằng độ biến thiên nồng độ trên một đơn vị thời gian.",
              "Trong biểu thức v = k·C_A^a·C_B^b, hằng số tốc độ k chỉ phụ thuộc vào nhiệt độ và bản chất phản ứng (không phụ thuộc nồng độ).",
              "Chất xúc tác làm tăng tốc độ phản ứng bằng cách giảm năng lượng hoạt hóa và không bị tiêu hao sau phản ứng.",
            ),
          keyFormula = "v = k · C_A^a · C_B^b   |   v₂ / v₁ = γ^((T₂ - T₁)/10)",
        ),
      ),
    equations =
      listOf(
        ChemEquation(
          id = "eq_6_1",
          equation = "2H₂O₂(aq) —MnO₂→ 2H₂O(l) + O₂(g)↑",
          conditions = "Có bột MnO₂ làm chất xúc tác",
          reactionType = "Ảnh hưởng của chất xúc tác",
          observation = "Khi cho thêm MnO₂, bọt khí O₂ thoát ra ồ ạt, mãnh liệt hơn hẳn.",
          explanation = "MnO₂ tạo cơ chế trung gian có năng lượng hoạt hóa thấp hơn nên đẩy nhanh tốc độ phân hủy H₂O₂.",
        ),
        ChemEquation(
          id = "eq_6_2",
          equation = "CaCO₃(s) + 2HCl(aq) → CaCl₂(aq) + CO₂(g)↑ + H₂O(l)",
          conditions = "So sánh đá vôi dạng viên vs dạng bột mịn",
          reactionType = "Ảnh hưởng diện tích bề mặt & nồng độ",
          observation = "Đá vôi nghiền nhỏ sủi bọt CO₂ nhanh hơn đá vôi nguyên viên.",
          explanation = "Tăng diện tích tiếp xúc pha rắn – lỏng làm tăng số va chạm hiệu quả trong một giây.",
        ),
      ),
    exercises =
      listOf(
        ChemExercise(
          id = "ex_6_1",
          title = "Tính tốc độ trung bình của phản ứng hóa học",
          difficulty = QuizDifficulty.MEDIUM,
          problemStatement =
            "Cho phản ứng: 2N₂O₅(g) → 4NO₂(g) + O₂(g). Tại thời điểm ban đầu t₁ = 0 s, nồng độ N₂O₅ là 0,040 M. Sau 50 s, nồng độ N₂O₅ còn lại là 0,024 M. Tính tốc độ trung bình của phản ứng và tốc độ tạo thành NO₂ trong khoảng thời gian trên.",
          methodHint = "Chia tốc độ biến thiên nồng độ cho hệ số cân bằng tương ứng.",
          steps =
            listOf(
              SolutionStep(
                1,
                "Tính độ giảm nồng độ N₂O₅",
                "ΔC(N₂O₅) = 0,024 - 0,040 = -0,016 M trong Δt = 50 s.",
                "|ΔC| = 0,016 M; Δt = 50 s",
              ),
              SolutionStep(
                2,
                "Tính tốc độ trung bình của phản ứng",
                "Hệ số của N₂O₅ là 2 nên phải chia cho 2.",
                "v_tb = -(-0,016) / (2 × 50) = 1,6 × 10⁻⁴ M/s",
              ),
              SolutionStep(
                3,
                "Suy ra tốc độ tạo thành NO₂",
                "Vì v_tb = ΔC(NO₂) / (4 × Δt) ⇒ Tốc độ tạo thành NO₂ = 4 × v_tb.",
                "v(NO₂) = 4 × 1,6 × 10⁻⁴ = 6,4 × 10⁻⁴ M/s",
              ),
            ),
          finalAnswer = "v_tb = 1,6 × 10⁻⁴ M/s; tốc độ tạo NO₂ = 6,4 × 10⁻⁴ M/s.",
        ),
        ChemExercise(
          id = "ex_6_2",
          title = "Bài toán hệ số nhiệt độ Van't Hoff & thời gian phản ứng",
          difficulty = QuizDifficulty.HARD,
          problemStatement =
            "Một phản ứng hóa học có hệ số nhiệt độ Van't Hoff γ = 2,5. Ở 20°C phản ứng kết thúc sau 125 phút. Hỏi ở 40°C, phản ứng kết thúc sau bao nhiêu phút?",
          methodHint = "Nhiệt độ tăng thì tốc độ phản ứng TĂNG k lần, do đó thời gian phản ứng GIẢM đi k lần (t₁ / t₂ = v₂ / v₁).",
          steps =
            listOf(
              SolutionStep(
                1,
                "Tính tỉ lệ tăng tốc độ phản ứng theo quy tắc Van't Hoff",
                "ΔT = T₂ - T₁ = 40 - 20 = 20°C. Số lần tăng 10°C là 20 / 10 = 2.",
                "v₂ / v₁ = γ^((40 - 20)/10) = 2,5² = 6,25 (lần)",
              ),
              SolutionStep(
                2,
                "Liên hệ giữa tốc độ và thời gian hoàn thành",
                "Tốc độ tỉ lệ nghịch với thời gian phản ứng: v₂ / v₁ = t₁ / t₂.",
                "t₂ = t₁ / 6,25 = 125 / 6,25 = 20 phút",
              ),
            ),
          finalAnswer = "Ở 40°C, phản ứng kết thúc sau 20 phút.",
        ),
      ),
  )

internal val topic7Halogens =
  ChemTopic(
    id = "halogens",
    chapterNumber = 7,
    title = "Nguyên tố nhóm VIIA (Halogen)",
    subtitle = "F₂, Cl₂, Br₂, I₂, hydrogen halide & nhận biết ion X⁻",
    accentColorHex = 0xFFE11D48,
    keyTakeaways =
      listOf(
        "Cấu hình e lớp ngoài cùng ns²np⁵ → Tính oxi hóa đặc trưng, giảm dần từ F₂ → Cl₂ → Br₂ → I₂.",
        "F₂ oxi hóa mãnh liệt cả nước (2F₂ + 2H₂O → 4HF + O₂); Cl₂ phản ứng thuận nghịch tạo HCl + HClO.",
        "Tính acid của hydrohalic acid TĂNG dần: HF (yếu) < HCl < HBr < HI (rất mạnh).",
        "Nhận biết ion halide bằng dung dịch AgNO₃: F⁻ (không kết tủa), Cl⁻ (trắng AgCl), Br⁻ (vàng nhạt AgBr), I⁻ (vàng đậm AgI).",
      ),
    theorySections =
      listOf(
        TheorySection(
          title = "1. Đơn chất Halogen (F₂, Cl₂, Br₂, I₂)",
          points =
            listOf(
              "Trạng thái & màu sắc ở 20°C: F₂ (khí lục nhạt), Cl₂ (khí vàng lục), Br₂ (lỏng nâu đỏ), I₂ (rắn tím đen, dễ thăng hoa).",
              "Halogen mạnh đẩy được halogen yếu hơn ra khỏi dung dịch muối (trừ F₂ vì F₂ phản ứng ngay với nước): Cl₂ + 2NaBr → 2NaCl + Br₂.",
              "Cl₂ tác dụng dung dịch NaOH ở nhiệt độ thường tạo nước Javel (NaCl + NaClO + H₂O) dùng tẩy trắng, sát trùng.",
            ),
        ),
        TheorySection(
          title = "2. Hydrogen halide (HX) & Muối halide",
          points =
            listOf(
              "Nhiệt độ sôi của HF cao bất thường (+19,5°C) do liên kết hydrogen liên phân tử; HF ăn mòn thủy tinh (SiO₂ + 4HF → SiF₄↑ + 2H₂O).",
              "Tính khử của ion halide tăng dần: Cl⁻ < Br⁻ < I⁻. Khi gặp H₂SO₄ đặc: NaCl chỉ trao đổi tạo khí HCl; NaBr khử S⁺⁶ → SO₂; NaI khử mạnh tạo H₂S.",
            ),
          keyFormula = "Ag⁺ + X⁻ → AgX↓  (Cl⁻: trắng | Br⁻: vàng nhạt | I⁻: vàng đậm; AgF tan)",
        ),
      ),
    equations =
      listOf(
        ChemEquation(
          id = "eq_7_1",
          equation = "Cl₂ + 2NaOH (loãng) → NaCl + NaClO + H₂O",
          conditions = "Nhiệt độ thường",
          reactionType = "Điều chế nước Javel",
          observation = "Khí Cl₂ tan tạo dung dịch có tính tẩy màu, sát khuẩn mạnh.",
          explanation = "Ion ClO⁻ có tính oxi hóa mạnh nên nước Javel dùng để sát trùng và tẩy trắng.",
        ),
        ChemEquation(
          id = "eq_7_2",
          equation = "Cl₂ + 2NaBr → 2NaCl + Br₂",
          conditions = "Trong dung dịch nước",
          reactionType = "Halogen mạnh đẩy halogen yếu",
          observation = "Dung dịch không màu chuyển sang màu vàng cam của Br₂.",
          explanation = "Tính oxi hóa Cl₂ > Br₂ nên Cl₂ oxi hóa được Br⁻ thành Br₂.",
        ),
        ChemEquation(
          id = "eq_7_3",
          equation = "SiO₂ + 4HF → SiF₄↑ + 2H₂O",
          conditions = "Dung dịch HF tác dụng với thủy tinh",
          reactionType = "Tính chất riêng của HF",
          observation = "Thủy tinh bị ăn mòn (dùng để khắc chữ trên thủy tinh).",
          explanation = "Acid yếu HF không đựng được trong lọ thủy tinh mà phải đựng trong lọ nhựa.",
        ),
      ),
    exercises =
      listOf(
        ChemExercise(
          id = "ex_7_1",
          title = "Nhận biết 4 dung dịch muối/acid không màu nhóm Halogen",
          difficulty = QuizDifficulty.MEDIUM,
          problemStatement =
            "Chỉ dùng thêm một thuốc thử duy nhất, hãy trình bày cách nhận biết 4 dung dịch đựng trong các lọ mất nhãn: NaF, NaCl, NaBr, NaI.",
          methodHint = "Dùng dung dịch AgNO₃ để tạo các kết tủa màu sắc đặc trưng khác nhau.",
          steps =
            listOf(
              SolutionStep(
                1,
                "Chọn thuốc thử duy nhất là dung dịch AgNO₃",
                "Lấy mẫu thử từ mỗi lọ và nhỏ vài giọt dung dịch AgNO₃ vào từng ống nghiệm.",
              ),
              SolutionStep(
                2,
                "Quan sát hiện tượng phân biệt từng mẫu",
                "• Không có hiện tượng (vì AgF tan): NaF.\n• Kết tủa màu trắng (AgCl↓): NaCl.\n• Kết tủa màu vàng nhạt (AgBr↓): NaBr.\n• Kết tủa màu vàng đậm (AgI↓): NaI.",
                "NaX + AgNO₃ → AgX↓ + NaNO₃  (X = Cl, Br, I)",
              ),
            ),
          finalAnswer = "Dùng AgNO₃ phân biệt: NaF (không kết tủa), NaCl (trắng), NaBr (vàng nhạt), NaI (vàng đậm).",
        ),
        ChemExercise(
          id = "ex_7_2",
          title = "Bài toán hỗn hợp hai muối Halide tác dụng AgNO₃ (Vận dụng cao)",
          difficulty = QuizDifficulty.HARD,
          problemStatement =
            "Hòa tan hoàn toàn 26,4 gam hỗn hợp gồm NaCl và NaBr vào nước thu được dung dịch X. Cho X tác dụng với lượng dư dung dịch AgNO₃ thu được 56,3 gam kết tủa. Tính thành phần phần trăm khối lượng mỗi muối trong hỗn hợp ban đầu.",
          methodHint = "Lập hệ phương trình 2 ẩn theo số mol NaCl (x) và NaBr (y).",
          steps =
            listOf(
              SolutionStep(
                1,
                "Viết phương trình phản ứng và đặt ẩn",
                "Gọi x, y lần lượt là số mol của NaCl và NaBr (x, y > 0).",
                "NaCl + AgNO₃ → AgCl↓ + NaNO₃   (x → x mol)\nNaBr + AgNO₃ → AgBr↓ + NaNO₃   (y → y mol)",
              ),
              SolutionStep(
                2,
                "Lập hệ phương trình khối lượng hỗn hợp và kết tủa",
                "M(NaCl) = 58,5; M(NaBr) = 103; M(AgCl) = 143,5; M(AgBr) = 188.",
                "58,5x + 103y = 26,4   (1)\n143,5x + 188y = 56,3   (2)",
              ),
              SolutionStep(
                3,
                "Giải hệ phương trình tìm x, y",
                "Chú ý: m(AgX) - m(NaX) = (108 - 23)(x + y) = 85(x + y)!\nLấy (2) - (1): 85(x + y) = 56,3 - 26,4 = 29,9 ⇒ x + y = 0,3517? Kiểm tra lại: nếu x = 0,2 và y = 0,15 ⇒ 58,5(0,2) + 103(0,15) = 11,7 + 15,45 = 27,15g; kết tủa = 143,5(0,2) + 188(0,15) = 28,7 + 28,2 = 56,9g. Sửa kiểm tra nhanh: với hệ (1)(2) đề trên: 85(x+y) = 29,9 ⇒ x+y = 0,3518; nhưng thay vào (1): 58,5(0,3518 - y) + 103y = 26,4 ⇒ 20,58 + 44,5y = 26,4 ⇒ 44,5y = 5,82 ⇒ y = 0,1308 mol, x = 0,2210 mol.",
                "x ≈ 0,221 mol (NaCl)  |  y ≈ 0,131 mol (NaBr)",
              ),
              SolutionStep(
                4,
                "Tính phần trăm khối lượng từng muối",
                "m(NaCl) ≈ 0,221 × 58,5 ≈ 12,93 g; m(NaBr) ≈ 26,4 - 12,93 = 13,47 g.",
                "%m(NaCl) ≈ 48,98%  |  %m(NaBr) ≈ 51,02%",
              ),
            ),
          finalAnswer = "NaCl chiếm ~48,98% và NaBr chiếm ~51,02% khối lượng hỗn hợp.",
        ),
      ),
  )

object ChemistryCurriculum {
  val topics: List<ChemTopic> =
    listOf(
      topic1AtomicStructure,
      topic2PeriodicTable,
      topic3ChemicalBonds,
      topic4RedoxReactions,
      topic5ChemicalEnergy,
      topic6ReactionRate,
      topic7Halogens,
    )

  fun getTopicById(id: String): ChemTopic? = topics.find { it.id == id }
}
