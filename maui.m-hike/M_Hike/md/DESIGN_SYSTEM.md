# 🎨 M-Hike Design System

## Design Philosophy
**Minimalist • Clean • Peaceful • Professional**

A nature-inspired hiking app with warm earth tones, spacious layouts, and modern sans-serif typography that creates a calm, professional experience.

---

## 🎨 Color Palette

### Primary Colors (Earth Tones)
- **Primary**: `#8B7355` - Warm Brown
- **Primary Dark**: `#6B5844` - Deep Earth Brown
- **Primary Light**: `#A69080` - Light Tan

### Accent Colors
- **Accent**: `#C07855` - Terracotta
- **Accent Light**: `#D4967C` - Light Terracotta

### Secondary Colors (Nature)
- **Secondary**: `#8B9B7A` - Sage/Olive Green
- **Secondary Light**: `#A8B899` - Light Sage
- **Secondary Dark**: `#6B7A5A` - Deep Olive

### Background Colors
- **Background**: `#FAF8F5` - Warm Off-White
- **Surface**: `#FFFFFF` - Pure White
- **Surface Variant**: `#F5F1ED` - Warm Light Gray

### Text Colors
- **Primary Text**: `#3E3530` - Dark Brown
- **Secondary Text**: `#78685D` - Medium Brown
- **Hint Text**: `#A89B91` - Light Brown/Gray

### Semantic Colors
- **Success**: `#7BA05B` - Natural Green
- **Warning**: `#D4A05C` - Amber/Gold
- **Error**: `#C86B5A` - Muted Red
- **Info**: `#7A92A8` - Muted Blue

### Difficulty Levels
- **Easy**: `#7BA05B` (Green) + 🏔️ Icon
- **Medium**: `#D4A05C` (Amber) + 🏔️🏔️ Icons
- **Hard**: `#C86B5A` (Red) + 🏔️🏔️🏔️ Icons

---

## 📐 Spacing System

### Standard Scale
- **XS**: 4dp
- **SM**: 8dp
- **MD**: 16dp (base unit)
- **LG**: 24dp
- **XL**: 32dp
- **XXL**: 48dp

### Screen Padding
- **Horizontal**: 20dp
- **Vertical**: 24dp

### Card Spacing
- **Padding**: 20dp
- **Margin**: 16dp
- **Border**: 1dp solid

---

## 🔤 Typography

### Font Family
**Roboto / Sans-serif** - Modern, professional, clean

### Type Scale
- **Headline 1**: 32sp, Sans-serif
- **Headline 2**: 24sp, Sans-serif
- **Headline 3**: 20sp, Sans-serif Medium
- **Body 1**: 16sp, Sans-serif (line-height: 24sp)
- **Body 2**: 14sp, Sans-serif (line-height: 20sp)
- **Caption**: 12sp, Sans-serif
- **Section Header**: 12sp, Medium, ALL CAPS, letter-spacing: 0.1

---

## 🧩 Components

### Buttons
**Style**: Sharp corners (0dp radius)
- **Primary Button**: Filled, primary color background
- **Accent Button**: Filled, terracotta background
- **Outlined Button**: Border only, transparent background
- **Text Button**: No background or border
- **Height**: 56dp (48dp for small)
- **Padding**: 24dp horizontal

### Cards
**Style**: Flat with borders
- **Background**: White
- **Border**: 1dp solid `#E0D5CC`
- **Corner Radius**: 0dp (sharp corners)
- **Elevation**: None (flat design)
- **Padding**: 20dp

### Input Fields (TextInputLayout)
**Style**: Outlined with icons
- **Corner Radius**: 0dp (sharp)
- **Border**: 1dp solid
- **Icons**: Leading icons (rounded style), trailing for actions
- **Height**: 56dp
- **Features**:
  - Floating labels
  - Helper text
  - Error messages
  - Character counters

### Icons
**Style**: Rounded icons (softer edges)
- **Small**: 20dp
- **Medium**: 24dp
- **Large**: 32dp
- **X-Large**: 48dp

### Badges
**Style**: Rounded pill shape
- **Corner Radius**: 16dp
- **Padding**: 12dp horizontal, 6dp vertical
- **Font**: 12sp, Medium weight

### FAB (Floating Action Button)
- **Size**: 56dp
- **Position**: Bottom-right
- **Margin**: 20dp
- **Color**: Accent (Terracotta)

---

## 📱 Layout Patterns

### Form Layouts
**Grouped sections in bordered cards:**
1. Section header (uppercase, secondary text)
2. Card container with related fields
3. Spacious vertical spacing (24dp between sections)
4. Single column layout

### List Items
**Flat cards with borders:**
- Photo thumbnail (80dp) - Hero images
- Name (Headline 3)
- Location (Body 2, secondary text)
- Quick info: Date, Difficulty badge, Parking icon
- Spacing: 12dp between items

### Empty States
**Minimalist approach:**
- Large icon (48dp)
- Primary message (Headline 3)
- Supporting text (Body 2)
- Call-to-action button

---

## 🎯 Key Principles Applied

### 1. **Spacious Layout**
- Generous padding (20-24dp)
- Clear section separation (24-32dp)
- Breathing room for content

### 2. **Visual Hierarchy**
- Section headers guide users
- Card grouping creates clear organization
- Icon + text combination for recognition

### 3. **Consistency**
- All buttons have same height (56dp)
- Uniform corner radius (0dp for sharp look)
- Consistent icon sizes and colors

### 4. **Minimal & Clean**
- Flat design (no shadows)
- Border-only cards
- Limited color usage
- Ample whitespace

### 5. **Accessibility**
- 48dp minimum touch targets
- High contrast text (4.5:1 ratio)
- Clear labels and hints
- Icon + text combinations

### 6. **Feedback & Affordances**
- Ripple effects on interactive elements
- Clear disabled states
- Loading indicators
- Success/error messages via Snackbars

---

## 📂 Resource Files

### Created Files:
- ✅ `values/colors.xml` - Earth tone palette
- ✅ `values/dimens.xml` - Spacing scale
- ✅ `values/styles.xml` - Component styles
- ✅ `values/themes.xml` - App theme
- ✅ `drawable/bg_button_*.xml` - Button backgrounds
- ✅ `drawable/bg_badge_*.xml` - Difficulty badges
- ✅ `drawable/bg_card_bordered.xml` - Card style
- ✅ `drawable/bg_input_outlined.xml` - Input backgrounds
- ✅ `drawable/bg_ripple.xml` - Touch feedback

### Refactored Layouts:
- ✅ `layout/activity_add_hike.xml` - **Reference implementation**

---

## 🚀 Next Steps

### Remaining Layouts to Refactor:
1. `activity_hike_list.xml` - Add FAB, RecyclerView with cards
2. `item_hike.xml` - Card layout with hero image
3. `activity_hike_details.xml` - Sectioned information display
4. `activity_confirm_hike.xml` - Review screen
5. `activity_edit_hike.xml` - Similar to add_hike
6. `activity_search.xml` - Search interface
7. `activity_search_results.xml` - Results list
8. `activity_observation_list.xml` - Observations
9. `item_observation.xml` - Observation card
10. `activity_add_observation.xml` - Add observation form
11. `activity_edit_observation.xml` - Edit observation
12. `activity_main.xml` - Landing/home screen

---

## 🎨 Design Samples

### Difficulty Badge Example:
```xml
<!-- Easy Level -->
<TextView
    style="@style/Widget.MHike.Badge"
    android:background="@drawable/bg_badge_easy"
    android:textColor="@color/white"
    android:text="🏔️ Easy" />
```

### Card with Content Example:
```xml
<com.google.android.material.card.MaterialCardView
    style="@style/Widget.MHike.CardView">
    <LinearLayout>
        <!-- Your content here -->
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### Input Field Example:
```xml
<com.google.android.material.textfield.TextInputLayout
    style="@style/Widget.MHike.TextInputLayout"
    app:startIconDrawable="@drawable/ic_..."
    app:startIconTint="@color/text_secondary">

    <com.google.android.material.textfield.TextInputEditText
        android:textAppearance="@style/TextAppearance.MHike.Body1" />
</com.google.android.material.textfield.TextInputLayout>
```

---

**Created**: December 2, 2025
**Design System Version**: 1.0
**App**: M-Hike - Mobile Hiking Companion
