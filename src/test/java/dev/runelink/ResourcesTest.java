package dev.runelink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.runelink.circle.Fault;
import dev.runelink.rune.Rune;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** O que o jogo só avisaria no log ou com uma textura roxa. */
class ResourcesTest {
    private static final Path ASSETS = assets();
    private static final Pattern REFERENCE = Pattern.compile("runelink:((?:block|item)/[a-z_]+)");

    @Test
    void languagesHaveTheSameTexts() throws IOException {
        JsonObject english = json(ASSETS.resolve("lang/en_us.json"));
        JsonObject portuguese = json(ASSETS.resolve("lang/pt_br.json"));
        assertEquals(english.keySet(), portuguese.keySet());
        for (Map.Entry<String, JsonElement> text : english.entrySet()) {
            assertEquals(details(text.getValue()), details(portuguese.get(text.getKey())), text.getKey());
        }
    }

    @Test
    void everyRuneAndFaultHasTexts() throws IOException {
        JsonObject english = json(ASSETS.resolve("lang/en_us.json"));
        for (Rune rune : Rune.values()) {
            String block = "block.runelink." + rune.getSerializedName() + "_rune";
            assertTrue(english.keySet().containsAll(List.of(block, block + ".hint", "runelink.rune." + rune.getSerializedName())), block);
        }
        for (Fault fault : Fault.values()) {
            assertTrue(english.has("runelink.circle." + fault.name().toLowerCase(Locale.ROOT)), fault.name());
        }
    }

    @Test
    void modelsAndTexturesExist() throws IOException {
        List<String> missing = new ArrayList<>();
        for (String folder : List.of("blockstates", "models")) {
            try (Stream<Path> files = Files.walk(ASSETS.resolve(folder))) {
                for (Path file : files.filter(Files::isRegularFile).toList()) {
                    Matcher matcher = REFERENCE.matcher(Files.readString(file));
                    while (matcher.find()) {
                        if (!Files.exists(ASSETS.resolve("models/" + matcher.group(1) + ".json"))
                                && !Files.exists(ASSETS.resolve("textures/" + matcher.group(1) + ".png"))) {
                            missing.add(file + ": " + matcher.group());
                        }
                    }
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    private static Path assets() {
        try {
            return Path.of(ResourcesTest.class.getResource("/assets/runelink/lang/en_us.json").toURI()).getParent().getParent();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static long details(JsonElement text) {
        return Pattern.compile("%s").matcher(text.getAsString()).results().count();
    }

    private static JsonObject json(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }
}
