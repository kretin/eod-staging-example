package com.example.staging;

import com.imsweb.staging.Staging;
import com.imsweb.staging.entities.Schema;
import com.imsweb.staging.entities.Input;
import com.imsweb.staging.eod.EodSchemaLookup;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

public class StagingDemo {

    public static void main(String[] args) {
        // Parse command-line arguments
        if (args.length < 3) {
            System.err.println("Usage: java -jar staging-example.jar <topography> <histology> <year> [behavior] [discriminator1] [discriminator2]");
            System.err.println("\nRequired arguments:");
            System.err.println("  topography    - ICD-O-3 topography code (e.g., C509 for Breast)");
            System.err.println("  histology     - ICD-O-3 histology code (e.g., 8070)");
            System.err.println("  year          - Year of diagnosis (e.g., 2024)");
            System.err.println("\nOptional arguments:");
            System.err.println("  behavior      - Behavior code (default: 3)");
            System.err.println("  discriminator1 - Schema discriminator 1");
            System.err.println("  discriminator2 - Schema discriminator 2");
            System.err.println("\nExample: java -jar staging-example.jar C509 8070 2024");
            System.exit(1);
        }

        String topography = args[0];
        String histology = args[1];
        String year = args[2];
        String behavior = args.length > 3 ? args[3] : "3";
        String discriminator1 = args.length > 4 ? args[4] : null;
        String discriminator2 = args.length > 5 ? args[5] : null;

        try {
            // (1) Load the latest EOD staging library from bundled resource
            String algorithmResource = "eod_public-3.3.zip";
            System.out.println("=== Loading EOD Staging Library ===");
            System.out.println("Algorithm resource: " + algorithmResource);

            // Load from classpath instead of filesystem
            InputStream resourceStream = StagingDemo.class.getClassLoader()
                .getResourceAsStream(algorithmResource);

            if (resourceStream == null) {
                throw new IllegalStateException(
                    "Algorithm file not found in classpath: " + algorithmResource);
            }

            Staging staging = Staging.getInstance(resourceStream);
            System.out.println("Loaded algorithm: " + staging.getAlgorithm());
            System.out.println("Version: " + staging.getVersion());
            System.out.println();

            // (2) Lookup the schema with provided parameters
            System.out.println("=== Looking up Schema ===");
            System.out.println("Topography: " + topography);
            System.out.println("Histology: " + histology);
            System.out.println("Year: " + year);
            System.out.println("Behavior: " + behavior);
            if (discriminator1 != null) {
                System.out.println("Discriminator 1: " + discriminator1);
            }
            if (discriminator2 != null) {
                System.out.println("Discriminator 2: " + discriminator2);
            }
            System.out.println();

            EodSchemaLookup lookup = new EodSchemaLookup(topography, histology);
            lookup.setInput("year_dx", year);
            lookup.setInput("behavior", behavior);
            if (discriminator1 != null) {
                lookup.setInput("discriminator_1", discriminator1);
            }
            if (discriminator2 != null) {
                lookup.setInput("discriminator_2", discriminator2);
            }

            List<Schema> results = staging.lookupSchema(lookup);

            if (results.isEmpty()) {
                System.out.println("No schema found for the given parameters");
                System.exit(1);
            }

            System.out.println("Found " + results.size() + " schema(s):");
            for (Schema schema : results) {
                System.out.println("  - Schema ID: " + schema.getId());
                System.out.println("    Name: " + schema.getName());

                Set<String> discriminators = schema.getSchemaDiscriminators();
                if (discriminators != null && !discriminators.isEmpty()) {
                    System.out.println("    Discriminators: " + discriminators);
                }
            }
            System.out.println();

            // Use the first schema for SSDI demonstration
            Schema selectedSchema = results.get(0);
            String schemaId = selectedSchema.getId();

            // (3) Lookup all of the SSDIs for that schema
            System.out.println("=== SSDIs (Site-Specific Data Items) for Schema: " + schemaId + " ===");
            System.out.println();

            List<? extends Input> inputs = selectedSchema.getInputs();

            int ssdiCount = 0;
            for (Input input : inputs) {
                // SSDIs typically have keys that start with specific prefixes or are marked as such
                String key = input.getKey();

                // Filter for site-specific data items
                // Common SSDI patterns include keys with "ssf", "size", "extension", etc.
                if (isSSDI(key)) {
                    ssdiCount++;
                    System.out.println("SSDI #" + ssdiCount + ":");
                    System.out.println("  Key: " + key);
                    System.out.println("  Name: " + input.getName());

                    if (input.getDescription() != null && !input.getDescription().isEmpty()) {
                        System.out.println("  Description: " + input.getDescription());
                    }

                    if (input.getDefault() != null && !input.getDefault().isEmpty()) {
                        System.out.println("  Default: " + input.getDefault());
                    }

                    if (input.getTable() != null && !input.getTable().isEmpty()) {
                        System.out.println("  Table: " + input.getTable());
                    }

                    if (input.getUnit() != null && !input.getUnit().isEmpty()) {
                        System.out.println("  Unit: " + input.getUnit());
                    }

                    if (input.getDecimalPlaces() != null) {
                        System.out.println("  Decimal Places: " + input.getDecimalPlaces());
                    }

                    if (input.getNaaccrItem() != null) {
                        System.out.println("  NAACCR Item: " + input.getNaaccrItem());
                    }

                    if (input.getNaaccrXmlId() != null && !input.getNaaccrXmlId().isEmpty()) {
                        System.out.println("  NAACCR XML ID: " + input.getNaaccrXmlId());
                    }

                    System.out.println();
                }
            }

            System.out.println("Total SSDIs found: " + ssdiCount);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Determines if an input key represents a Site-Specific Data Item (SSDI).
     * SSDIs are inputs that are specific to certain cancer sites/schemas.
     */
    private static boolean isSSDI(String key) {
        if (key == null) {
            return false;
        }

        // Common patterns for SSDIs in EOD
        return key.startsWith("ssf") ||
               key.startsWith("size_") ||
               key.contains("_size") ||
               key.startsWith("extension") ||
               key.startsWith("nodes") ||
               key.startsWith("sentinel") ||
               key.startsWith("grade") ||
               key.contains("_eval") ||
               key.contains("_clinical") ||
               key.contains("_pathological") ||
               (key.startsWith("eod_") && !key.equals("eod_primary_tumor") &&
                !key.equals("eod_regional_nodes") && !key.equals("eod_mets"));
    }
}
