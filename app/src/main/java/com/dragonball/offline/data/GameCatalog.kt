package com.dragonball.offline.data

import com.dragonball.offline.model.BossCategory
import com.dragonball.offline.model.BossModel
import com.dragonball.offline.model.BuffBonusType
import com.dragonball.offline.model.ItemOption
import com.dragonball.offline.model.MapDef
import com.dragonball.offline.model.OsinShopItem

object GameCatalog {
    val maps: List<MapDef> = listOf(
        MapDef(0, "Làng Aru", "Trái Đất", "NPC Ông Gôhan (Tắt cheat)"),
        MapDef(5, "Đảo Kamê", "Trái Đất", "NPC Lý Tiểu Nương (54), Quy Lão"),
        MapDef(7, "Làng Mori", "Namếc", "NPC Moori (Tắt cheat)"),
        MapDef(14, "Làng Kakarot", "Xayda", "NPC Paragus (Tắt cheat)"),
        MapDef(42, "Vách núi đen", "Namếc", "NPC Dr. Myuu → Map 179"),
        MapDef(52, "Đại Hội Võ Thuật", "Trái Đất", "Giải Ngoại hạng (hồi 60 phút)"),
        MapDef(68, "Thung lũng Nappa", "Fide", "Săn Kuku, Mập đầu đinh, Rambo"),
        MapDef(84, "Siêu Thị", "Trái Đất", "NPC Ký gửi (Bổ trợ cấp 2)"),
        MapDef(100, "Thị trấn Ginder", "Tương lai", "Xên Bọ Hung & Black Goku"),
        MapDef(105, "Cánh đồng tuyết", "Cooler", "Cooler & Cooler 2"),
        MapDef(114, "Cổng Phi Thuyền", "Mabư 12h", "Boss Mabư 12h (Hóa đá/Chậm)"),
        MapDef(126, "Thành phố Santa", "Trái Đất", "Hirudegarn (mở mọi lúc)"),
        MapDef(154, "Hành tinh Bill", "Thần", "Shop Ôsin • Whis • Chế Thiên Sứ"),
        MapDef(155, "Hành tinh ngục tù", "Ngục tù", "Boss Cumber (rơi Thần Linh)"),
        MapDef(163, "Làng Plant nguyên thủy", "Quá khứ", "Boss Chilled (2 dạng biến hình)"),
        MapDef(179, "Phòng thí nghiệm Myuu", "Bí mật", "Boss Baby (3 dạng) • Overlay gốc", hasCustomOverlay = true)
    )

    fun mapName(mapId: Int): String = maps.find { it.id == mapId }?.name ?: "Map $mapId"

    val osinShopItems: List<OsinShopItem> = listOf(
        OsinShopItem(
            itemId = 880,
            iconId = 8060,
            name = "Cua rang me",
            buffDesc = "+5% sức đánh trong 10 phút",
            isGem = true,
            cost = 10L,
            durationSec = 600,
            bonusType = BuffBonusType.ATK_PCT,
            bonusPct = 5
        ),
        OsinShopItem(
            itemId = 881,
            iconId = 8061,
            name = "Bạch tuộc nướng",
            buffDesc = "+5% sát thương chí mạng trong 10 phút",
            isGem = true,
            cost = 10L,
            durationSec = 600,
            bonusType = BuffBonusType.CRIT_PCT,
            bonusPct = 5
        ),
        OsinShopItem(
            itemId = 882,
            iconId = 8062,
            name = "Tôm tẩm bột chiên xù",
            buffDesc = "+5% HP tối đa trong 10 phút",
            isGem = false,
            cost = 500_000L,
            durationSec = 600,
            bonusType = BuffBonusType.HP_PCT,
            bonusPct = 5
        )
    )

    val kyGuiV2Items: List<OsinShopItem> = listOf(
        OsinShopItem(
            itemId = 752,
            iconId = 7079,
            name = "Bánh tét",
            buffDesc = "+20% HP/KI/Sức đánh trong 45 phút",
            isGem = true,
            cost = 15L,
            durationSec = 2700,
            bonusType = BuffBonusType.ALL_CAKE_PCT,
            bonusPct = 20,
            isCake = true
        ),
        OsinShopItem(
            itemId = 753,
            iconId = 7080,
            name = "Bánh chưng",
            buffDesc = "+30% HP/KI/Sức đánh trong 45 phút",
            isGem = true,
            cost = 25L,
            durationSec = 2700,
            bonusType = BuffBonusType.ALL_CAKE_PCT,
            bonusPct = 30,
            isCake = true
        )
    )

    val babyChatF1 = listOf(
        "Hôm nay sẽ là ngày đáng nhớ đây!",
        "Ta sẽ kí sinh vào người Vegeta để đạt dạng hoàn hảo!",
        "Đến lúc ta hấp thu ngươi rồi!",
        "Ngươi không thể thắng nổi ta! Từ bỏ đi!!",
        "Hê hê hê, ngươi sẽ trở thành một phần của ta thôi!"
    )

    val babyChatF2 = listOf(
        "Các ngươi nghĩ có thể chạy được sao!?",
        "Ta cũng ngạc nhiên với tốc độ của mình sau khi kí sinh Vegeta!",
        "Sức mạnh này đã tăng lên gấp bội!",
        "Đã đến lúc ta đạt đến trạng thái hoàn hảo!"
    )

    val babyChatF3 = listOf(
        "Baby đã đạt đến dạng hoàn hảo rồi!",
        "Ngươi có thể giúp ta làm nóng cơ thể lên không!?",
        "Thì ta đã bảo đây chỉ là làm nóng cơ thể mà!!",
        "Giờ ngươi chỉ là rác rưởi mà thôi!"
    )

    val chilledChat = listOf(
        "Trận địa pháo mini",
        "Trận địa pháo mini!",
        "Ta là Chilled, tổ tiên của dòng họ Fide!",
        "Các ngươi định cản đường ta sao?",
        "Làng Plant này sẽ thuộc về ta!",
        "Nhãi ranh, chuẩn bị đón nhận cơn thịnh nộ đi!",
        "Sức mạnh này chỉ mới là khởi đầu thôi!"
    )

    val tdhsBlindChats = listOf("Chói mắt quá", "Mù mắt ta rồi", "Đui mắt rồi")

    val botTauntChats = listOf(
        "pk ko ku",
        "solo 1 ván ko bạn",
        "test dame tí ko",
        "làm ván giao hữu ko bro",
        "ra đây làm ván nào",
        "đứng đó làm gì, pk ko",
        "giao lưu vài chiêu ko",
        "solo nhẹ ván ko"
    )

    val botAcceptChats = listOf("tui nè", "solo đi", "đây nè bạn", "làm ván luôn")
    val botExpireChats = listOf("sợ à =))", "thôi để lần sau", "gà thế", "chán ghê")
    val botWinChats = listOf("gà quá bro =))", "còn non lắm", "gg nhé", "tập thêm đi bạn")
    val botLoseChats = listOf("mạnh thế", "cay thế", "ảo thật đấy", "chịu thua luôn")

    data class ItemPreset(
        val id: Int,
        val name: String,
        val category: String,
        val defaultOptions: List<ItemOption> = emptyList()
    )

    val knownItemTemplates: Map<Int, ItemPreset> = buildMap {
        for (star in 1..7) {
            put(13 + star, ItemPreset(13 + star, "Ngọc Rồng $star sao", "Ngọc Rồng"))
        }
        put(190, ItemPreset(190, "Vàng", "Tiền tệ"))
        put(880, ItemPreset(880, "Cua rang me", "Bổ trợ Ôsin"))
        put(881, ItemPreset(881, "Bạch tuộc nướng", "Bổ trợ Ôsin"))
        put(882, ItemPreset(882, "Tôm tẩm bột chiên xù", "Bổ trợ Ôsin"))
        put(752, ItemPreset(752, "Bánh tét", "Ký gửi cấp 2"))
        put(753, ItemPreset(753, "Bánh chưng", "Ký gửi cấp 2"))
        put(1150, ItemPreset(1150, "Cuồng nộ cấp 2", "Ký gửi cấp 2"))
        put(1151, ItemPreset(1151, "Bổ huyết cấp 2", "Ký gửi cấp 2"))
        put(1152, ItemPreset(1152, "Bổ khí cấp 2", "Ký gửi cấp 2"))
        put(1153, ItemPreset(1153, "Giáp xên cấp 2", "Ký gửi cấp 2"))
        put(985, ItemPreset(985, "Cải trang Chilled", "Cải trang", listOf(ItemOption(50, 12), ItemOption(106, 0), ItemOption(154, 0), ItemOption(93, 7))))
        put(986, ItemPreset(986, "Cải trang Chilled 2", "Cải trang", listOf(ItemOption(50, 15), ItemOption(106, 0), ItemOption(154, 0), ItemOption(93, 7))))
        put(1785, ItemPreset(1785, "Cải trang Baby", "Cải trang", listOf(ItemOption(50, 25), ItemOption(77, 25), ItemOption(103, 25), ItemOption(94, 15), ItemOption(5, 15), ItemOption(93, 1))))
        put(1786, ItemPreset(1786, "Cải trang Super Baby", "Cải trang", listOf(ItemOption(50, 28), ItemOption(77, 28), ItemOption(103, 28), ItemOption(94, 18), ItemOption(5, 16), ItemOption(93, 1))))
        put(1788, ItemPreset(1788, "Cải trang Baby Khỉ", "Cải trang", listOf(ItemOption(50, 30), ItemOption(77, 30), ItemOption(103, 30), ItemOption(94, 20), ItemOption(5, 20), ItemOption(93, 1))))
        put(549, ItemPreset(549, "Cải trang Xên Bọ Hung", "Cải trang", listOf(ItemOption(8, 5), ItemOption(50, 20))))
        put(577, ItemPreset(577, "Cải trang Mabư mập", "Cải trang", listOf(ItemOption(24, 1), ItemOption(25, 1), ItemOption(26, 1), ItemOption(77, 22))))
        for (id in 1048..1062) {
            put(id, ItemPreset(id, "Trang bị Thiên Sứ #$id", "Thiên Sứ", listOf(ItemOption(50, 35), ItemOption(77, 35))))
        }
        put(1214, ItemPreset(1214, "Sách Tuyệt Kỹ", "Bà Hạt Mít"))
    }

    val costumePresets: List<ItemPreset> = listOf(
        knownItemTemplates.getValue(549),
        knownItemTemplates.getValue(577),
        knownItemTemplates.getValue(1785),
        knownItemTemplates.getValue(1788),
        knownItemTemplates.getValue(985),
        knownItemTemplates.getValue(986)
    )

    fun resolveItemName(id: Int): String = knownItemTemplates[id]?.name ?: "Item #$id"

    fun initialBosses(): List<BossModel> = listOf(
        // World Bosses (exact worldBossOrder from AdminMenu.java)
        BossModel("tdst_namek_4", "Số 4 Namek", BossCategory.WORLD, 1, 7, "Làng Mori", 2_000_000L, 2_000_000L, 2_500, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("tdst_namek_3", "Số 3 Namek", BossCategory.WORLD, 2, 7, "Làng Mori", 3_500_000L, 3_500_000L, 3_000, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("tdst_namek_2", "Số 2 Namek", BossCategory.WORLD, 3, 7, "Làng Mori", 5_000_000L, 5_000_000L, 4_000, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("tdst_namek_1", "Số 1 Namek", BossCategory.WORLD, 4, 7, "Làng Mori", 8_000_000L, 8_000_000L, 5_500, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("tdst_namek_tdt", "TĐT Namek", BossCategory.WORLD, 5, 7, "Làng Mori", 12_000_000L, 12_000_000L, 7_000, dropSummary = "Ngọc Rồng, Vàng"),
        BossModel("tdst_fide_tdt", "TĐT", BossCategory.WORLD, 15, 68, "Thung lũng Nappa", 20_000_000L, 20_000_000L, 10_000, dropSummary = "Ngọc Rồng 4-7 sao"),
        BossModel("bojack", "Bojack", BossCategory.WORLD, 21, 5, "Đảo Kamê", 35_000_000L, 35_000_000L, 14_000, dropSummary = "Chỉ rơi Ngọc xanh"),
        BossModel("fide_dai_ca", "Fide Đại Ca", BossCategory.WORLD, 30, 68, "Thung lũng Nappa", 60_000_000L, 60_000_000L, 18_000, dropSummary = "Đã bỏ skill bom • Rơi Ngọc Rồng"),
        BossModel("android_13", "Android 13", BossCategory.WORLD, 42, 100, "Thị trấn Ginder", 80_000_000L, 80_000_000L, 20_000, dropSummary = "Vàng, Sao pha lê"),
        BossModel("pic", "Pic", BossCategory.WORLD, 51, 100, "Thị trấn Ginder", 90_000_000L, 90_000_000L, 22_000, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("xen_bo_hung", "Xên Bọ Hung", BossCategory.WORLD, 60, 100, "Thị trấn Ginder", 120_000_000L, 120_000_000L, 26_000, dropSummary = "Cải trang Xên (Option 8 hút HP/KI)"),
        BossModel("black_goku", "Black Goku", BossCategory.WORLD, 70, 100, "Thị trấn Ginder", 160_000_000L, 160_000_000L, 32_000, dropSummary = "Đã bỏ spawn Nhà Bunma • Nhẫn / Thần Linh"),
        BossModel("cooler", "Cooler", BossCategory.WORLD, 80, 105, "Cánh đồng tuyết", 180_000_000L, 180_000_000L, 34_000, maxForms = 2, dropSummary = "Đồ Thần Linh, Vàng"),
        BossModel("mabu_12h", "Mabư 12h", BossCategory.WORLD, 85, 114, "Cổng Phi Thuyền", 220_000_000L, 220_000_000L, 38_000, isMabu12h = true, dropSummary = "Hóa đá / Chậm / Tàng hình • Cải trang Mabư"),
        BossModel("baby", "Baby", BossCategory.WORLD, 90, 179, "Phòng thí nghiệm Myuu", 200_000_000L, 200_000_000L, 50_000, maxForms = 3, quotes = babyChatF1, dropSummary = "40% Thần Linh • 31% CT Baby • 14% SPL • 15% NR 2-7★", xPos = 0.72f),
        BossModel("chilled", "Chilled", BossCategory.WORLD, 100, 163, "Làng Plant nguyên thủy", 150_000_000L, 150_000_000L, 35_000, maxForms = 2, quotes = chilledChat, dropSummary = "Vàng (x32000) & Cải trang Chill / Chill 2", xPos = 0.70f),
        BossModel("cumber", "Cumber", BossCategory.WORLD, 110, 155, "Hành tinh ngục tù", 400_000_000L, 400_000_000L, 65_000, dropSummary = "Tăng tỉ lệ rơi Đồ Thần Linh & Ngọc Rồng"),
        BossModel("fide_vang", "Fide Vàng", BossCategory.WORLD, 120, 155, "Hành tinh ngục tù", 550_000_000L, 550_000_000L, 75_000, dropSummary = "Đồ Thần Linh, Ngọc Rồng"),

        // 12 Mini-Bosses (exact MINI_BOSS_NAMES from AdminMenu.java)
        BossModel("mini_kuku", "Kuku", BossCategory.MINI, 201, 68, "Thung lũng Nappa", 800_000L, 800_000L, 900, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("mini_mdd", "Mập đầu đinh", BossCategory.MINI, 202, 68, "Thung lũng Nappa", 1_200_000L, 1_200_000L, 1_200, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("mini_rambo", "Rambo", BossCategory.MINI, 203, 68, "Thung lũng Nappa", 1_600_000L, 1_600_000L, 1_500, dropSummary = "Vàng, Ngọc xanh"),
        BossModel("mini_odo", "Ở dơ", BossCategory.MINI, 204, 0, "Làng Aru", 500_000L, 500_000L, 500, dropSummary = "Xuất hiện thường xuyên hơn"),
        BossModel("mini_antrom", "Ăn trộm", BossCategory.MINI, 205, 5, "Đảo Kamê", 300_000L, 300_000L, 200, dropSummary = "Hạ gục nhận cơn mưa ngọc xanh!"),
        BossModel("mini_soi", "Sói Héc Quyn", BossCategory.MINI, 206, 0, "Làng Aru", 600_000L, 600_000L, 600, dropSummary = "Xuất hiện thường xuyên hơn"),
        BossModel("mini_broly", "Super Broly", BossCategory.MINI, 207, 5, "Đảo Kamê", 15_000_000L, 15_000_000L, 8_000, dropSummary = "Tự xuất hiện không cần kích • Rơi Đệ tử"),
        BossModel("mini_virut", "Virut", BossCategory.MINI, 208, 14, "Làng Kakarot", 2_500_000L, 2_500_000L, 2_000, dropSummary = "Mini-boss mới • Vàng & Ngọc"),
        BossModel("mini_raiti", "Raiti", BossCategory.MINI, 209, 14, "Làng Kakarot", 3_000_000L, 3_000_000L, 2_400, dropSummary = "Mini-boss mới • Vàng & Ngọc"),
        BossModel("mini_pilap", "Pi láp", BossCategory.MINI, 210, 0, "Làng Aru", 900_000L, 900_000L, 700, dropSummary = "Tiểu đội Pilaf • Ngọc Rồng"),
        BossModel("mini_mai", "Mai", BossCategory.MINI, 211, 0, "Làng Aru", 750_000L, 750_000L, 600, dropSummary = "Tiểu đội Pilaf • Ngọc xanh"),
        BossModel("mini_su", "Su", BossCategory.MINI, 212, 0, "Làng Aru", 750_000L, 750_000L, 600, dropSummary = "Tiểu đội Pilaf • Ngọc xanh")
    )

    val starGroup0 = intArrayOf(230, 231, 232, 234, 235, 236, 238, 239, 240, 242, 243, 244, 246, 247, 248, 250, 251, 252, 266, 267, 268, 270, 271, 272, 274, 275, 276)
    val starGroup1 = intArrayOf(254, 255, 256, 258, 259, 260, 262, 263, 264, 278, 279, 280)
    val babyCostumes = intArrayOf(1785, 1786, 1788)
}
