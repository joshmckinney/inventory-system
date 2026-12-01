# Inventory Management System

A JavaFX desktop application for tracking inventory parts (`In-House` and `Outsourced`) and products with associated part lists, stock levels, and pricing.

Data is held in memory and seeded with sample pizzeria parts and products on startup; changes are not persisted between runs.

## Screenshots

### Main Screen
![Main Screen](docs/screenshots/main-screen.png)

### Parts
| Add Part | Modify Part |
| --- | --- |
| ![Add Part](docs/screenshots/add-part.png) | ![Modify Part](docs/screenshots/modify-part.png) |

### Products
![Add Product](docs/screenshots/add-product.png)

![Modify Product](docs/screenshots/modify-product.png)

## Features

- Manage in-house parts (tracked by Machine ID) and outsourced parts (tracked by Company Name), including converting between the two.
- Create and edit products linked to one or more associated parts.
- Search parts and products by ID or partial name.
- Input validation for numeric fields, `min <= inv <= max` stock bounds, and deletion safeguards for parts still attached to a product.

## Requirements

- JDK 21 (OpenJFX 21 dependencies are resolved by Gradle)
- A desktop display session to launch the UI

## Usage

```bash
# Run the application
./gradlew run

# Run tests and Checkstyle checks
./gradlew check

# Build JAR and distribution archives
./gradlew build
```

## License

[MIT](LICENSE)
