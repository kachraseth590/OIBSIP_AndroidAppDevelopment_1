# Unit Converter App 📐⚖️🌡️

A clean, beautiful Android unit converter app built with **Java** and **XML**, featuring a dark Material Design UI with smooth animations.

---

## Screenshots

> Add your screenshots here after building the app.

---

## Features

- ✅ **3 Conversion Categories** — Length, Weight, Temperature
- ✅ **17 Units** across all categories
- ✅ **Instant Results** — auto-converts when you change units
- ✅ **Swap Button** — flip From/To units in one tap
- ✅ **Formula Display** — shows the exact conversion formula used
- ✅ **Auto Scroll** — scrolls to result automatically after converting
- ✅ **Smooth Animations** — button press, card highlight, result fade-in
- ✅ **Dark Theme** — custom gradient UI with purple/teal accent palette

---

## Supported Units

### 📐 Length (8 units)
| Unit | Symbol |
|------|--------|
| Millimeter | mm |
| Centimeter | cm |
| Meter | m |
| Kilometer | km |
| Inch | in |
| Foot | ft |
| Yard | yd |
| Mile | mi |

### ⚖️ Weight (6 units)
| Unit | Symbol |
|------|--------|
| Milligram | mg |
| Gram | g |
| Kilogram | kg |
| Metric Ton | t |
| Ounce | oz |
| Pound | lb |

### 🌡️ Temperature (3 units)
| Unit | Symbol |
|------|--------|
| Celsius | °C |
| Fahrenheit | °F |
| Kelvin | K |

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java |
| UI | XML Layouts |
| Design | Material Design Components |
| Animations | Android ObjectAnimator / AnimatorSet |
| Min SDK | 21 (Android 5.0 Lollipop) |
| Target SDK | 34 (Android 14) |

---

## Project Structure

```
app/src/main/
├── java/com/kktdeveloper/unitconverter/
│   ├── MainActivity.java        # UI logic, animations, scroll
│   ├── ConverterEngine.java     # All conversion formulas
│   └── UnitCategory.java        # Enum for category types
│
└── res/
    ├── layout/
    │   ├── activity_main.xml        # Main screen layout
    │   ├── spinner_item.xml         # Custom spinner selected item
    │   └── spinner_dropdown_item.xml
    ├── drawable/
    │   ├── gradient_primary.xml     # Convert button gradient
    │   ├── bg_result_card.xml       # Result section background
    │   ├── bg_category_*.xml        # Per-category card styles
    │   ├── ic_ruler / weight / temperature .xml
    │   └── ...
    └── values/
        ├── colors.xml
        ├── strings.xml
        ├── themes.xml
        └── dimens.xml
```

---

## How to Run

1. Clone or download this repository
2. Open the project in **Android Studio**
3. Let Gradle sync complete
4. Run on an emulator or physical device (Android 5.0+)

---

## How It Works

**Conversion Logic (`ConverterEngine.java`)**

- **Length & Weight** use a base-unit strategy — every unit has a fixed factor to convert to a base unit (meters for length, grams for weight), then from base to the target unit.
- **Temperature** uses direct formulas since Celsius, Fahrenheit, and Kelvin don't share a linear ratio.

```java
// Example: Length conversion via meters as base
double inMeters = value * LENGTH_TO_METER[fromIndex];
return inMeters / LENGTH_TO_METER[toIndex];

// Example: Temperature via Celsius as bridge
double celsius = (fahrenheit - 32) * 5.0 / 9.0;
double kelvin  = celsius + 273.15;
```

---

## Developer

**KKT Developer**
- Package: `com.kktdeveloper.unitconverter`
- Built with ❤️ using Android Studio

---

## License

This project is open for learning and portfolio use.
