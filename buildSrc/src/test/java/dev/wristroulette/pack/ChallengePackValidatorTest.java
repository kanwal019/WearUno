package dev.wristroulette.pack;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ChallengePackValidatorTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();
    private ChallengePackValidator validator;
    private Path file;
    private ObjectNode pack;
    private ArrayNode categories;
    private ArrayNode challenges;

    @Before public void createFixture() throws IOException {
        validator = new ChallengePackValidator(Path.of(System.getProperty("pack.schema")));
        file = folder.newFile("pack.json").toPath();
        pack = new ObjectMapper().createObjectNode()
            .put("schemaVersion", 1).put("packId", "party-essentials")
            .put("version", "1.0.0").put("language", "en");
        categories = pack.putArray("categories");
        challenges = pack.putArray("challenges");
        for (int i = 1; i <= 7; i++) {
            String category = "category-" + i;
            categories.addObject().put("id", category).put("name", "Category " + i);
            for (String level : new String[]{"casual", "party"}) {
                for (int n = 1; n <= 10; n++) {
                    String id = category + "-" + level + "-" + n;
                    challenges.addObject().put("id", id).put("categoryId", category)
                        .put("level", level).put("text", "Prompt " + id);
                }
            }
        }
    }

    private void validate() throws IOException {
        Files.writeString(file, pack.toString());
        validator.validate(file);
    }

    private void reject(String reason) {
        var error = assertThrows(IllegalArgumentException.class, this::validate);
        assertTrue(error.getMessage(), error.getMessage().contains(reason));
    }

    @Test public void acceptsCompletePack() throws IOException {
        validate();
    }

    @Test public void rejectsDuplicateCategoryIds() {
        ((ObjectNode) categories.get(1)).put("id", "category-1");
        reject("Duplicate category ID");
    }

    @Test public void rejectsDuplicateChallengeIds() {
        ((ObjectNode) challenges.get(1)).put("id", challenges.get(0).path("id").asText());
        reject("Duplicate challenge ID");
    }

    @Test public void rejectsUnknownCategory() {
        ((ObjectNode) challenges.get(0)).put("categoryId", "missing");
        reject("Unknown category");
    }

    @Test public void rejectsBlankPrompt() {
        ((ObjectNode) challenges.get(0)).put("text", " \t\n");
        reject("violates the schema");
    }

    @Test public void rejectsUnsupportedLevel() {
        ((ObjectNode) challenges.get(0)).put("level", "other");
        reject("violates the schema");
    }

    @Test public void rejectsUnbalancedPoolsEvenWith140Prompts() {
        ((ObjectNode) challenges.get(0)).put("level", "party");
        reject("needs 10 prompts");
    }

    @Test public void rejectsMissingCategoryEvenWhenRemainingPoolsAreComplete() {
        categories.remove(6);
        while (challenges.size() > 120) {
            challenges.remove(120);
        }
        reject("Expected seven categories");
    }

    @Test public void rejectsWrongLanguage() {
        pack.put("language", "fr");
        reject("English party-essentials");
    }

    @Test public void rejectsEmptyFile() throws IOException {
        Files.writeString(file, "");
        assertThrows(IllegalArgumentException.class, () -> validator.validate(file));
    }

    @Test public void rejectsUnsupportedSchemaVersion() {
        pack.put("schemaVersion", 2);
        reject("violates the schema");
    }

    @Test public void rejectsMissingMetadata() {
        pack.remove("version");
        reject("violates the schema");
    }

    @Test public void rejectsMalformedJson() throws IOException {
        Files.writeString(file, "{");
        assertThrows(IOException.class, () -> validator.validate(file));
    }
}
