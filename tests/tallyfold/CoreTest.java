package tallyfold;

import static tallyfold.Words.Key.*;

public class CoreTest {
    public static void main(String[] args) {
        Slip slip = new Slip();
        assert !slip.ready() && slip.status() == READY;
        slip.edit("Bolt\nBolt\nSeal\nSeal\nSeal\n007", "Bolt\nSeal\n007\nClip");
        slip.compare();
        assert slip.ready() && slip.matched() == 3;
        assert slip.missing() == 3 && slip.extraCount() == 1;
        assert slip.rows().toString().equals("{Bolt=1, Seal=2}");
        assert slip.status() == DIFFERENCES;

        slip.edit(" 007\r\n\r7\t\nBolt\nA  B\n　封条 \n新\t品\n", "7\nbolt\rA B\r\n\t封条\n新\t品");
        slip.compare();
        assert slip.matched() == 3 && slip.missing() == 3 && slip.extraCount() == 2;
        assert slip.rows().toString().equals("{007=1, Bolt=1, A  B=1}");

        slip.edit("\n\t　", " \r\n");
        slip.compare();
        assert !slip.ready() && slip.status() == BOTH_BLANK;
        slip.edit("a", "a\n");
        slip.compare();
        assert slip.ready() && slip.matched() == 1 && slip.status() == ALL_MATCH;
        slip.edit("", "x\ny\nx");
        assert !slip.ready() && slip.matched() == 0 && slip.status() == READY;
        slip.compare();
        assert slip.ready() && slip.extraCount() == 3 && slip.missing() == 0;

        assert slip.extra() && slip.copy().equals("x\nx\ny");
        slip.copied(true);
        assert slip.status() == COPIED;
        slip.select(false);
        assert slip.rows().isEmpty() && slip.copy().isEmpty() && slip.status() == NONE_MISSING;
        slip.edit("Bolt\nBolt\nSeal\nSeal\n007", "Bolt\n007");
        assert slip.copy().isEmpty() && slip.rows().isEmpty() && slip.extraCount() == 0;
        slip.compare();
        assert !slip.extra() && slip.copy().equals("Bolt\nSeal\nSeal");
        slip.copied(false);
        assert slip.status() == COPY_FAILED;
        slip.select(true);
        assert slip.status() == NONE_EXTRA;

        String limit = new String(new char[Slip.LIMIT]).replace('\0', 'x');
        slip.edit(limit, "");
        slip.compare();
        assert slip.missing() == 1 && slip.copy().equals(limit);
        slip.edit("x", limit + "y");
        slip.compare();
        assert slip.status() == TOO_LONG && !slip.ready() && slip.copy().isEmpty();
        assert slip.expected().equals(limit) && slip.received().isEmpty();
        slip.edit("a", "a");
        slip.compare();
        slip.reject();
        slip.compare();
        assert !slip.ready() && slip.status() == TOO_LONG && slip.matched() == 0;
    }
}
