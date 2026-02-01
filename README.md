# EOD Staging Client Java Demo

This project demonstrates the use of the [staging-client-java](https://github.com/imsweb/staging-client-java) library to work with cancer staging algorithms.

## Features

The demo application demonstrates:
1. Loading the latest EOD staging library
2. Looking up the correct schema based on topography, histology, diagnosis year, and optional parameters
3. Listing all Site-Specific Data Items (SSDIs) for that schema with all their attributes

## Prerequisites

- Java 8 or higher
- Gradle (or use the Gradle wrapper)

## EOD Algorithm

The EOD algorithm file (`eod_public-3.3.zip`) is **included** in this project in the `resources/` directory, so no separate download is required. The application will automatically use the bundled version.

## Build

```bash
gradle build
```

## Run

### Command-Line Arguments

The application requires the following arguments:

**Required:**
- `topography` - ICD-O-3 topography code (e.g., C509 for Breast, C119 for Nasopharynx)
- `histology` - ICD-O-3 histology code (e.g., 8070 for Squamous cell carcinoma)
- `year` - Year of diagnosis (e.g., 2024)

**Optional:**
- `behavior` - Behavior code (default: 3 for malignant)
- `discriminator1` - Schema discriminator 1 (if required by schema)
- `discriminator2` - Schema discriminator 2 (if required by schema)

### Using Gradle

**Breast cancer example:**
```bash
gradle run --args="C509 8070 2024"
```

**Nasopharynx example:**
```bash
gradle run --args="C119 8070 2024"
```

**With optional behavior:**
```bash
gradle run --args="C509 8070 2024 3"
```

### Using the JAR

First, build the distribution:

```bash
gradle installDist
```

Then run:

```bash
./build/install/staging-example/bin/staging-example C509 8070 2024
```

## Example Output

```bash
$ gradle run --args="C509 8070 2024"
```

```
=== Loading EOD Staging Library ===
Algorithm path: resources/eod_public-3.3.zip
Loaded algorithm: eod_public
Version: 3.3

=== Looking up Schema ===
Topography: C509
Histology: 8070
Year: 2024
Behavior: 3

Found 1 schema(s):
  - Schema ID: breast
    Name: Breast

=== SSDIs (Site-Specific Data Items) for Schema: breast ===

SSDI #1:
  Key: size_clin
  Name: Tumor Size Clinical
  Table: tumor_size_clinical_breast_34385
  NAACCR Item: 752
  NAACCR XML ID: tumorSizeClinical

SSDI #2:
  Key: size_path
  Name: Tumor Size Pathological
  Table: tumor_size_pathological_breast_85445
  NAACCR Item: 754
  NAACCR XML ID: tumorSizePathologic

...

Total SSDIs found: 12
```

## Project Structure

```
staging-example/
├── build.gradle                    # Gradle build configuration
├── settings.gradle                 # Gradle settings
├── resources/
│   └── eod_public-3.3.zip         # Bundled EOD algorithm file
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── example/
│                   └── staging/
│                       └── StagingDemo.java    # Main demonstration class
└── README.md
```

## Dependency

This project uses:

```gradle
implementation 'com.imsweb:staging-client-java:11.9.0'
```

## License

This demo project is for educational purposes. The staging-client-java library has its own license terms.
