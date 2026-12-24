package tallyfold;

import java.awt.datatransfer.Clipboard;
import java.io.File;
import java.nio.file.Files;
import java.util.Locale;
import javax.swing.SwingUtilities;

/** Check the saved preference from a separate VM so an in-memory cache cannot pass. */
public final class RestartTest {
    static void verify(File profile, int index, Words words) throws Exception {
        String java = new File(System.getProperty("java.home"),"bin/java").getPath();
        Process child = new ProcessBuilder(java, "-ea", "-Djava.awt.headless=true",
                "-Djava.util.prefs.userRoot=" + profile, "-Duser.home=" + profile,
                "-cp",System.getProperty("java.class.path"),RestartTest.class.getName(),
                Integer.toString(index),words.name()).inheritIO().start();
        if (child.waitFor() != 0) throw new AssertionError("Restart failed for " + words);
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.FRANCE);
        if (args.length == 2) {
            SwingUtilities.invokeAndWait(() -> {
                TallyFold app = new TallyFold(new Clipboard("test"));
                assert app.language.getSelectedIndex() == Integer.parseInt(args[0]);
                assert app.words == Words.valueOf(args[1]);
                assert app.expected.getText().isEmpty() && app.received.getText().isEmpty();
                assert !app.copy.isEnabled() && app.ledger.getRowCount() == 0;
            });
            return;
        }
        File profile = Files.createTempDirectory("restart-profile").toFile();
        System.setProperty("java.util.prefs.userRoot",profile.getAbsolutePath());
        SwingUtilities.invokeAndWait(() -> {
            TallyFold app = new TallyFold(new Clipboard("test"));
            app.expected.setText("Private order");
            app.compare.doClick(0);
            app.language.setSelectedIndex(3);
        });
        verify(profile,3,Words.HANT);
    }
}
