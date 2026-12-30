package dev.wristroulette.pack;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

final class ChallengePackValidator {
    private final ObjectMapper mapper = new ObjectMapper()
        .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private final JsonSchema schema;

    ChallengePackValidator(Path schemaFile) throws IOException {
        schema = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012)
            .getSchema(mapper.readTree(schemaFile.toFile()));
    }

    void validate(Path packFile) throws IOException {
        JsonNode pack = mapper.readTree(packFile.toFile());
        if (pack == null || pack.isMissingNode()) {
            throw new IllegalArgumentException("Empty pack: " + packFile);
        }
        var errors = schema.validate(pack);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(packFile + " violates the schema: " + errors);
        }
        if (!pack.path("packId").asText().equals("party-essentials")
                || !pack.path("language").asText().equals("en")) {
            throw new IllegalArgumentException("Expected the English party-essentials pack");
        }

        // JSON Schema validates individual entries. Check IDs and pool sizes across entries.
        Map<String, Map<String, Integer>> counts = new HashMap<>();
        for (JsonNode category : pack.path("categories")) {
            String id = category.path("id").asText();
            if (counts.put(id, new HashMap<>()) != null) {
                throw new IllegalArgumentException("Duplicate category ID: " + id);
            }
            if (category.path("name").asText().isBlank()) {
                throw new IllegalArgumentException("Blank category name: " + id);
            }
        }
        if (counts.size() != 7) {
            throw new IllegalArgumentException("Expected seven categories");
        }

        var ids = new HashSet<String>();
        for (JsonNode challenge : pack.path("challenges")) {
            String id = challenge.path("id").asText();
            if (!ids.add(id)) {
                throw new IllegalArgumentException("Duplicate challenge ID: " + id);
            }
            if (challenge.path("text").asText().isBlank()) {
                throw new IllegalArgumentException("Blank prompt: " + id);
            }
            String category = challenge.path("categoryId").asText();
            if (!counts.containsKey(category)) {
                throw new IllegalArgumentException("Unknown category " + category + " for " + id);
            }
            counts.get(category).merge(challenge.path("level").asText(), 1, Integer::sum);
        }
        counts.forEach((category, levels) -> {
            for (String level : List.of("casual", "party")) {
                int count = levels.getOrDefault(level, 0);
                if (count != 10) {
                    throw new IllegalArgumentException(category + " / " + level
                        + " needs 10 prompts, found " + count);
                }
            }
        });
    }
}
