package tallyfold;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import tallyfold.Words.Key;

/** In-memory comparison state. Counts are units, map entries are distinct names. */
public final class Slip {
    public static final int LIMIT = 50000;
    public String expected() { return expected; }
    public String received() { return received; }

    public void reject() {
        edit(expected, received);
        status = Key.TOO_LONG;
    }

    private String expected = "", received = "";
    private Map<String,Integer> missing = Collections.emptyMap(), extra = Collections.emptyMap();
    private int matched, missingCount, extraCount;
    private Key status = Key.READY;
    private boolean ready, showExtra;

    public int matched() { return matched; }
    public int missing() { return missingCount; }
    public int extraCount() { return extraCount; }
    public boolean ready() { return ready; }
    public Key status() { return status; }
    public Map<String,Integer> rows() { return Collections.unmodifiableMap(showExtra ? extra : missing); }

    public void edit(String expected, String received) {
        if (expected.length() > LIMIT || received.length() > LIMIT) {
            reject();
            return;
        }
        this.expected = expected;
        this.received = received;
        ready = false;
        status = Key.READY;
        matched = missingCount = extraCount = 0;
        missing = extra = Collections.emptyMap();
    }

    private static boolean space(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c);
    }

    private static Map<String,Integer> count(String text) {
        Map<String,Integer> result = new LinkedHashMap<>();
        for (String line : text.split("[\r\n]")) {
            int start = 0, end = line.length();
            while (start < end && space(line.charAt(start))) start++;
            while (end > start && space(line.charAt(end - 1))) end--;
            if (start < end) result.merge(line.substring(start, end), 1, Integer::sum);
        }
        return result;
    }

    public void compare() {
        if (status == Key.TOO_LONG) return;
        missing = count(expected);
        extra = count(received);
        matched = missingCount = extraCount = 0;
        for (Map.Entry<String,Integer> entry : missing.entrySet()) {
            String item = entry.getKey();
            int got = extra.getOrDefault(item, 0);
            int pairs = Math.min(entry.getValue(), got);
            matched += pairs;
            if (got == pairs) extra.remove(item);
            else extra.put(item, got - pairs);
            entry.setValue(entry.getValue() - pairs);
            missingCount += entry.getValue();
        }
        missing.values().removeIf(n -> n == 0);
        for (int n : extra.values()) extraCount += n;
        ready = matched + missingCount + extraCount > 0;
        if (!ready) status = Key.BOTH_BLANK;
        else select(missingCount == 0 && extraCount > 0);
    }

    public boolean extra() { return showExtra; }
    public void select(boolean showExtra) {
        if (!ready) return;
        this.showExtra = showExtra;
        if (missingCount + extraCount == 0) status = Key.ALL_MATCH;
        else if (!rows().isEmpty()) status = Key.DIFFERENCES;
        else status = showExtra ? Key.NONE_EXTRA : Key.NONE_MISSING;
    }

    public String copy() {
        StringBuilder lines = new StringBuilder();
        for (Map.Entry<String,Integer> row : rows().entrySet()) {
            for (int i = 0; i < row.getValue(); i++) {
                if (lines.length() > 0) lines.append('\n');
                lines.append(row.getKey());
            }
        }
        return lines.toString();
    }

    public void copied(boolean ok) {
        if (!rows().isEmpty()) status = ok ? Key.COPIED : Key.COPY_FAILED;
    }
}
