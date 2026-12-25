import com.nata.scraper.Models;
import java.util.ArrayList;
import java.util.List;

/**
 * Tes JVM pengelompokan pilihan Instagram (v1.9.1): Foto
 * (termasuk Thumbnail) dan Video dipisah, urutan asli dalam
 * kelompok dipertahankan, TikTok/platform lain tidak
 * dikelompokkan. Jalankan seperti PreviewThumbTest.
 */
public class InstagramGroupTest {
    static int checks = 0;

    static void check(boolean cond, String name) {
        checks++;
        if (!cond) throw new AssertionError("GAGAL: " + name);
    }

    static Models.MediaOption opt(String label, Models.Kind kind) {
        return new Models.MediaOption(label, "https://example.invalid/x",
                kind, "jpg", false, null);
    }

    public static void main(String[] args) {
        // Story IG campuran pola FastDL: Foto, Thumbnail, Video, ...
        List<Models.MediaOption> ig = new ArrayList<>();
        ig.add(opt("Foto 1 (dari FastDL)", Models.Kind.IMAGE));
        ig.add(opt("Thumbnail (dari FastDL)", Models.Kind.IMAGE));
        ig.add(opt("Video MP4 (dari FastDL)", Models.Kind.VIDEO));
        ig.add(opt("Thumbnail (dari FastDL)", Models.Kind.IMAGE));
        ig.add(opt("Video MP4 2 (dari FastDL)", Models.Kind.VIDEO));
        Models.MediaOption audio = opt("Audio saja (dari FastDL)",
                Models.Kind.AUDIO);
        audio.extractAudio = true;
        ig.add(audio);

        List<List<Integer>> groups =
                Models.instagramGroups("Instagram", ig);
        check(groups.size() == 3, "IG punya 3 kelompok");
        check(groups.get(Models.GROUP_PHOTO).toString().equals("[0, 1, 3]"),
                "Foto+Thumbnail satu kelompok urutan asli: "
                        + groups.get(Models.GROUP_PHOTO));
        check(groups.get(Models.GROUP_VIDEO).toString().equals("[2, 4, 5]"),
                "Video (+audio ekstrak) satu kelompok urutan asli: "
                        + groups.get(Models.GROUP_VIDEO));
        check(groups.get(Models.GROUP_OTHER).isEmpty(), "Lainnya kosong");

        // TikTok tidak diubah tampilannya: tanpa pengelompokan.
        check(Models.instagramGroups("TikTok", ig).isEmpty(),
                "TikTok tidak dikelompokkan");
        check(Models.instagramGroup("TikTok", ig.get(0))
                        == Models.GROUP_NONE,
                "opsi TikTok GROUP_NONE");
        check(Models.instagramGroups("Facebook", ig).isEmpty(),
                "Facebook tidak dikelompokkan");
        check(Models.instagramGroups(null, ig).isEmpty(),
                "platform null aman");
        check(Models.isInstagram("Instagram"), "isInstagram");
        check(!Models.isInstagram("TikTok"), "bukan IG");

        // Carousel foto murni: semua masuk Foto, Video kosong.
        List<Models.MediaOption> carousel = new ArrayList<>();
        carousel.add(opt("Foto 1", Models.Kind.IMAGE));
        carousel.add(opt("Foto 2", Models.Kind.IMAGE));
        List<List<Integer>> cg =
                Models.instagramGroups("Instagram", carousel);
        check(cg.get(Models.GROUP_PHOTO).size() == 2
                        && cg.get(Models.GROUP_VIDEO).isEmpty(),
                "carousel semua Foto");

        // Label sumber sekali: FastDL + audio ekstrak + ukuran.
        check(Models.commonOptionSource(ig).equals("FastDL"),
                "sumber bersama FastDL walau ada Audio saja");
        check(Models.stripOptionSource("Foto 1 (dari FastDL)")
                .equals("Foto 1"), "strip sumber polos");
        check(Models.stripOptionSource("Foto 1 (dari FastDL) \u2022 1.1 MB")
                .equals("Foto 1 \u2022 1.1 MB"), "strip sumber + ukuran");
        List<Models.MediaOption> sized = new ArrayList<>();
        sized.add(opt("Foto 1 (dari FastDL) \u2022 1.1 MB",
                Models.Kind.IMAGE));
        check(Models.commonOptionSource(sized).equals("FastDL"),
                "sumber dengan akhiran ukuran");
        List<Models.MediaOption> mixed = new ArrayList<>();
        mixed.add(opt("Video MP4 (dari FastDL)", Models.Kind.VIDEO));
        mixed.add(opt("Video MP4 (dari InDown)", Models.Kind.VIDEO));
        check(Models.commonOptionSource(mixed).isEmpty(),
                "campur sumber kosong (label chip dipertahankan)");
        List<Models.MediaOption> none = new ArrayList<>();
        none.add(opt("Video MP4", Models.Kind.VIDEO));
        check(Models.commonOptionSource(none).isEmpty(),
                "tanpa sumber kosong");
        check(Models.optionSource("Audio saja (M4A, diekstrak dari "
                + "video di HP)").isEmpty(), "audio ekstrak bukan sumber");

        System.out.println("InstagramGroupTest OK (" + checks + " cek)");
    }
}
