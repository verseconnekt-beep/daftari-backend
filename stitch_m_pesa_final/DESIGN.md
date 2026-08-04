---
name: Sovereign Ledger
colors:
  surface: '#f9f9f9'
  surface-dim: '#dadada'
  surface-bright: '#f9f9f9'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f3f3'
  surface-container: '#eeeeee'
  surface-container-high: '#e8e8e8'
  surface-container-highest: '#e2e2e2'
  on-surface: '#1a1c1c'
  on-surface-variant: '#4d4732'
  inverse-surface: '#2f3131'
  inverse-on-surface: '#f1f1f1'
  outline: '#7e775f'
  outline-variant: '#d0c6ab'
  surface-tint: '#705d00'
  primary: '#705d00'
  on-primary: '#ffffff'
  primary-container: '#ffd700'
  on-primary-container: '#705e00'
  inverse-primary: '#e9c400'
  secondary: '#5f5e5f'
  on-secondary: '#ffffff'
  secondary-container: '#e2dfe0'
  on-secondary-container: '#636263'
  tertiary: '#5e5e5e'
  on-tertiary: '#ffffff'
  tertiary-container: '#dbd9d9'
  on-tertiary-container: '#5e5f5f'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffe16d'
  primary-fixed-dim: '#e9c400'
  on-primary-fixed: '#221b00'
  on-primary-fixed-variant: '#544600'
  secondary-fixed: '#e5e2e3'
  secondary-fixed-dim: '#c8c6c7'
  on-secondary-fixed: '#1b1b1c'
  on-secondary-fixed-variant: '#474647'
  tertiary-fixed: '#e4e2e2'
  tertiary-fixed-dim: '#c7c6c6'
  on-tertiary-fixed: '#1b1c1c'
  on-tertiary-fixed-variant: '#464747'
  background: '#f9f9f9'
  on-background: '#1a1c1c'
  surface-variant: '#e2e2e2'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
  display-data:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 32px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  container-margin: 1.25rem
  gutter-md: 1rem
  stack-sm: 0.5rem
  stack-md: 1.5rem
  stack-lg: 2.5rem
---

## Brand & Style

This design system embodies a **Modern Minimalist** aesthetic tailored for high-stakes data management and personal accounting. The brand personality is precise, authoritative, and focused, aiming to evoke a sense of clarity and absolute control over one's information. 

The visual language balances "heavyweight" typography and high-contrast data points with significant whitespace to reduce cognitive load. By utilizing a "soft-utility" approach, the interface feels professional yet accessible, avoiding the coldness of traditional enterprise software through rounded geometry and vibrant action cues.

## Colors

The palette is built on a foundation of high-contrast neutrals to ensure data legibility. 

- **Primary (#FFD700):** A vibrant "Sovereign Yellow" reserved exclusively for primary actions, active navigation states, and critical progress indicators.
- **Secondary (#1A1A1B):** An "Off-Black" used for primary headers and body text to provide maximum contrast without the harshness of pure black.
- **Tertiary (#707070):** A mid-tone grey for secondary information, metadata, and placeholder text.
- **Neutral (#F7F7F7):** A soft off-white background that reduces screen glare and provides a warm, sophisticated canvas for content cards.

## Typography

This design system utilizes **Inter** across all levels to maintain a systematic and utilitarian feel. The hierarchy is strictly enforced through weight variations rather than just size.

- **Data Emphasis:** Large numerical values use the `display-data` style for immediate scanning of ledger balances and counts.
- **Readability:** Body text maintains a generous line height to ensure long-form notes or transaction descriptions remain legible.
- **Micro-copy:** Metadata (like dates and timestamps) utilizes the `label-sm` style in Tertiary Grey to create a clear visual distinction from primary content.

## Layout & Spacing

The layout follows a **fluid grid** model with a consistent 8px baseline rhythm. 

- **Margins:** Mobile screens utilize a fixed 20px (1.25rem) side margin to prevent content from touching the edges.
- **Vertical Rhythm:** Content blocks are separated by `stack-md` for related items and `stack-lg` for new sections.
- **Alignment:** All data points within cards should be vertically centered or top-aligned based on the specific content density. Text-heavy cards favor 16px internal padding (gutter-md).

## Elevation & Depth

Visual hierarchy is achieved through **Tonal Layering** and **Ambient Shadows**.

1.  **Level 0 (Base):** The Neutral background (#F7F7F7).
2.  **Level 1 (Cards):** White (#FFFFFF) surfaces with a very soft, diffused shadow (0px 4px 20px rgba(0,0,0,0.04)). This creates a subtle lift that distinguishes interactive zones.
3.  **Level 2 (Floating Actions):** The Primary yellow FAB (Floating Action Button) uses a more pronounced shadow (0px 8px 24px rgba(255, 215, 0, 0.3)) to emphasize its status as the most important interaction on the screen.

## Shapes

The shape language is defined by **large, friendly radii** to offset the serious nature of the ledger data. 

- **Cards & Containers:** Use a base 16px (1rem) radius.
- **Chips & Buttons:** Use a fully pill-shaped (rounded-full) geometry to make them feel like distinct, touchable objects.
- **Input Fields:** Maintain the 8px (0.5rem) soft radius for a balance between modern aesthetics and professional structure.

## Components

### Buttons & Actions
- **Primary FAB:** A circular 56px button in Sovereign Yellow with a centered icon.
- **Tertiary Actions:** "Learn more" or "Edit" links use Primary Yellow text with no background.

### Cards
- **Data Cards:** White backgrounds with internal padding of 20px. Use `label-sm` for headers and `display-data` for the primary values.
- **List Items:** Separated by thin 1px light-grey dividers. Items have a 16px vertical padding.

### Inputs & Selectors
- **Outlined Fields:** 1px border using Tertiary Grey, moving to Primary Yellow on focus.
- **Pill Chips:** Small, low-contrast background chips with `label-sm` text for status tags or categories.
- **Switches:** Use a soft-grey track; when active, the thumb or track should adopt the Primary Yellow color.

### Navigation
- **Bottom Bar:** Fixed height with 3-4 primary destinations. Icons use Primary Yellow only for the active state; inactive states are rendered in Tertiary Grey.