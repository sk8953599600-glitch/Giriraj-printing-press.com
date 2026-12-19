package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "articles",
    indices = [Index(value = ["slug"], unique = true)]
)
data class BlogArticleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val slug: String,
    val title: String,
    val hindiSubtitle: String = "",
    val category: String = "Guide",
    val summary: String,
    val content: String,
    val authorName: String = "Giriraj Printing Press",
    val readMinutes: Int = 4,
    val metaDescription: String = "",
    val heroResName: String = "bag_zari_aur_zewar",
    val isPublished: Boolean = true,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "policy_pages")
data class PolicyPageEntity(
    @PrimaryKey val slug: String,
    val title: String,
    val hindiTitle: String = "",
    val summary: String,
    val content: String,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "adsense_settings")
data class AdSenseSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val adsEnabled: Boolean = false,
    val publisherId: String = "",
    val adClientId: String = "",
    val headerAdSlotId: String = "",
    val homepageMidSlotId: String = "",
    val articleInContentSlotId: String = "",
    val footerAdSlotId: String = "",
    val showHeaderPlacement: Boolean = false,
    val showHomepagePlacement: Boolean = true,
    val showArticlePlacement: Boolean = true,
    val showFooterPlacement: Boolean = false,
    val adsTxtContent: String = "",
    val verificationHeadSnippet: String = "",
    val siteDomainUrl: String = "",
    val verificationStatus: String = "Not Configured",
    val updatedAt: Long = System.currentTimeMillis()
)

object PolicySlugs {
    const val ABOUT_US = "about-us"
    const val CONTACT_US = "contact-us"
    const val PRIVACY_POLICY = "privacy-policy"
    const val TERMS_CONDITIONS = "terms-and-conditions"
    const val DISCLAIMER = "disclaimer"
    const val SHIPPING_DELIVERY = "shipping-and-delivery"
    const val RETURN_CANCELLATION = "return-and-cancellation"
}

fun defaultSeedArticles(now: Long = System.currentTimeMillis()): List<BlogArticleEntity> = listOf(
    BlogArticleEntity(
        slug = "bopp-carry-bags-guide",
        title = "Complete Guide to BOPP Laminated Carry Bags",
        hindiSubtitle = "बीओपीपी लैमिनेटेड कैरी बैग की पूरी जानकारी",
        category = "Materials",
        summary = "Discover why BOPP laminated bags offer sharp multicolor print clarity, moisture protection, and superior retail durability.",
        content = """
            BOPP (Biaxially Oriented Polypropylene) laminated carry bags combine a strong woven or non-woven base fabric with a thin, crystal-clear laminated film layer. This film locks printing ink underneath the surface so logos stay sharp, scratch-resistant, and vibrant across repeated customer uses.

            Why Retail Showrooms Prefer BOPP Bags
            • Moisture & Scuff Resistance: Printed brand colors resist rubbing, light rain, and warehouse handling.
            • Gloss & Matte Finish Options: Glossy lamination highlights bright photography and food packaging; matte lamination suits luxury apparel, footwear, and jewellery boutiques.
            • Heavy Load Strength: Typically produced from 90 GSM to 120+ GSM, giving box-style stability for shoe boxes, denim stacks, and gift hampers.

            Best Uses
            Garment showrooms, footwear stores, electronics dealers, cosmetic outlets, and bulk promotional events benefit most from BOPP carry bags because every bag acts as a reusable walking billboard.

            Ordering Tip
            When requesting a quote, specify whether you want glossy or matte film, single-side or double-side printing, bottom/side gusset depth, and your preferred MOQ (usually starting around 500–1,000 pieces for custom print runs).
        """.trimIndent(),
        readMinutes = 4,
        metaDescription = "Learn how BOPP laminated carry bags work, gloss vs matte finishes, GSM ranges, and retail applications.",
        heroResName = "bag_agarwal_zone",
        sortOrder = 1,
        createdAt = now - 80_000_000L,
        updatedAt = now - 80_000_000L
    ),
    BlogArticleEntity(
        slug = "non-woven-carry-bags-guide",
        title = "Non-Woven Carry Bags: Reusable, Crisp & Practical",
        hindiSubtitle = "नॉन-वोवन कैरी बैग: मजबूत, पुनः प्रयोज्य और किफायती",
        category = "Materials",
        summary = "Understand polypropylene non-woven fabric, ultrasonic sealing, color availability, and ideal everyday shop applications.",
        content = """
            Non-woven carry bags are manufactured from spunbond polypropylene fibers bonded together using heat and pressure rather than traditional weaving. The result is a soft, fabric-like, lightweight bag that prints cleanly and can be reused many times by shoppers.

            Key Advantages
            • Affordable Custom Branding: Lower unit cost than rigid paper or heavy canvas, making it ideal for daily retail counters.
            • Rich Base Colors: Available in yellow, maroon, black, white, royal blue, forest green, peach, and festive shades to match your shop identity.
            • Ultrasonic Heat Sealing: Seams and handles are fused without loose threads, helping prevent sudden side tearing.

            Common Handle Styles
            • D-Cut: Punched oval handle inside the bag panel — economical for pharmacies, bakeries, and light garments.
            • Loop Handle: External soft handle welded onto the top — preferred by boutiques and apparel stores.
            • W-Cut (U-Cut): Vest-style deep-gusset carrier for supermarkets, sweet boxes, and kirana deliveries.

            Sustainability Note
            Non-woven bags last far longer than single-use thin film bags when customers reuse them for shopping and storage, reducing frequent waste. Always verify local regional rules regarding permissible GSM minimums in your city.
        """.trimIndent(),
        readMinutes = 4,
        metaDescription = "Complete overview of virgin non-woven carry bags, handle styles, ultrasonic sealing, and local retail uses.",
        heroResName = "bag_zari_aur_zewar",
        sortOrder = 2,
        createdAt = now - 70_000_000L,
        updatedAt = now - 70_000_000L
    ),
    BlogArticleEntity(
        slug = "carry-bag-sizes-explained",
        title = "Carry Bag Sizes Explained: Width × Height × Gusset",
        hindiSubtitle = "कैरी बैग साइज गाइड: चौड़ाई × ऊँचाई × गसेट",
        category = "Buying Guide",
        summary = "Stop guessing bag dimensions. Learn how to measure retail items properly so shirts, saree boxes, and footwear fit smoothly.",
        content = """
            Carry bag sizes are written in inches using three measurements: Width × Height × Gusset (for example, 14 × 10 × 4 in). Flat bags without side or bottom expansion use two measurements (Width × Height, such as 10 × 14 in).

            Quick Reference Chart
            • 8 × 12 in (Flat D-Cut): Jewellery pouches, mobile accessories, medicines, cosmetics.
            • 10 × 14 in (D-Cut / Loop): Shirts, single kurtis, gift frames, stationery, small garment orders.
            • 12 × 16 × 3 in (Loop): Trousers, two-piece ethnic sets, boutique shopping.
            • 14 × 10 × 4 in (Wide Loop): Saree boxes, sweet trays, horizontal gift packs.
            • 16 × 12 × 4 in (Box Loop): Men's wear stacks, sweaters, kids' apparel, light footwear boxes.
            • 18 × 14 × 5 in (Heavy Loop): Bridal wear, large shoe cartons, winter jackets, bulk orders.

            How to Measure Before Ordering
            Place your largest product box flat on a table. Measure its front width, height, and thickness (depth). Add 1.5 to 2 inches of comfort allowance on width and height, and match the gusset slightly wider than the box thickness so customers can slide items in and out without creasing.
        """.trimIndent(),
        readMinutes = 5,
        metaDescription = "Standard carry bag size chart in inches with width, height, and gusset guidance for Indian retail shops.",
        heroResName = "bag_brothers_sheet",
        sortOrder = 3,
        createdAt = now - 60_000_000L,
        updatedAt = now - 60_000_000L
    ),
    BlogArticleEntity(
        slug = "gsm-explained-for-carry-bags",
        title = "GSM Explained: Choosing 60, 70, 80, 100 or 120 GSM",
        hindiSubtitle = "जीएसएम (GSM) क्या होता है? सही मजबूती कैसे चुनें",
        category = "Buying Guide",
        summary = "GSM stands for Grams per Square Meter. See how thickness impacts load capacity, feel, regulatory compliance, and cost per bag.",
        content = """
            GSM means Grams per Square Meter — it measures fabric density and thickness. Higher GSM produces a thicker, firmer carry bag that supports heavier weight and feels noticeably more premium in a customer's hand.

            Practical GSM Guide
            • 60 GSM: Lightweight and budget-friendly. Best for medicines, light gifts, dry snacks, and everyday D-Cut / W-Cut retail runs (check applicable local state thickness norms before ordering).
            • 70 GSM: Versatile middle-ground for readymade garments, photo frames, and general boutique counters.
            • 80 GSM: The most popular showroom grade. Holds crisp screen printing, stands nicely upright, and handles 3–5 kg loads confidently.
            • 90–100 GSM: Heavy boutique standard for footwear cartons, ethnic wear, and festive gift packs.
            • 110–120+ GSM (often BOPP laminated): Flagship luxury carrier built for bulky boxes and heavy repeat reuse.

            Tip for Balancing Budget & Prestige
            Instead of choosing the cheapest GSM for a premium store, pair your average order weight with a comfortable margin. A slightly stronger bag encourages customers to keep reusing it — extending your printed logo's reach far beyond the day of purchase.
        """.trimIndent(),
        readMinutes = 4,
        metaDescription = "Understand GSM thickness for non-woven and BOPP carry bags from 60 GSM to 120 GSM with load recommendations.",
        heroResName = "bag_krishna_textorium",
        sortOrder = 4,
        createdAt = now - 50_000_000L,
        updatedAt = now - 50_000_000L
    ),
    BlogArticleEntity(
        slug = "loop-handle-carry-bags-guide",
        title = "Why Loop Handle Carry Bags Win for Retail Showrooms",
        hindiSubtitle = "लूप हैंडल कैरी बैग शोरूम और बुटीक के लिए क्यों खास हैं",
        category = "Styles",
        summary = "Compare box-style loop handles against D-Cut and W-Cut options for comfort, shelf presence, and repeat customer use.",
        content = """
            Loop handle carry bags feature two separate strap handles heat-sealed or stitched along the top panel. Unlike punched D-Cut handles, loop handles distribute weight smoothly across the palm and provide the full front face of the bag as uninterrupted space for your logo.

            Key Design Benefits
            • Full Print Area: No cutout hole breaking up your brand header or crest.
            • Comfortable Carrying: Shoppers can hang loop bags easily over their wrist or motorcycle hook without straining fingers.
            • Box-Style Gusset Structure: Bottom and side gussets help flat shoe boxes, folded shirts, and saree boxes sit neatly upright.
            • Color Contrast Options: Pair a deep matte charcoal bag with champagne gold ink, or a bright yellow bag with deep charcoal handles and typography.

            When to Choose Loop vs D-Cut
            Choose Loop Handle for apparel showrooms, jewellery stores, footwear outlets, and festive gifting where presentation matters. Choose D-Cut for high-volume, light, fast-moving counters where minimizing per-piece cost is the top priority.
        """.trimIndent(),
        readMinutes = 3,
        metaDescription = "Benefits of loop handle carry bags for garment showrooms, boutiques, and footwear stores.",
        heroResName = "bag_brand_addiction",
        sortOrder = 5,
        createdAt = now - 40_000_000L,
        updatedAt = now - 40_000_000L
    ),
    BlogArticleEntity(
        slug = "carry-bag-manufacturing-process",
        title = "Inside Carry Bag Manufacturing: From Roll to Dispatch",
        hindiSubtitle = "कैरी बैग कैसे बनते हैं: रॉ मटेरियल से डिस्पैच तक",
        category = "Process",
        summary = "A step-by-step look at fabric roll selection, ink mixing, printing registration, ultrasonic bag making, and quality inspection.",
        content = """
            Behind every neat custom carry bag lies a coordinated multi-stage manufacturing workflow designed to deliver sharp registration, consistent color, and reliable seam strength.

            Step 1 — Fabric & GSM Selection
            Master rolls of virgin polypropylene non-woven fabric (or laminated BOPP rolls) are selected in the exact GSM, width, and base color specified on your order sheet.

            Step 2 — Artwork Proof & Screen/Cylinder Setup
            Your shop logo, tagline, phone numbers, social handles, and address are proportioned cleanly for the bag dimensions. Digital proofs are shared for approval before ink hits fabric.

            Step 3 — Precision Printing
            Depending on order volume and color count, bags undergo flexographic, screen, or gravure/offset printing. Inks are balanced for opacity — for example, dense metallic gold on matte black or deep charcoal on marigold yellow.

            Step 4 — Ultrasonic Cutting, Gusseting & Handle Sealing
            Automated bag-making lines fold side/bottom gussets, weld handles firmly via ultrasonic bonding, and cut each bag to crisp tolerances.

            Step 5 — Inspection & Bundle Packing
            Finished batches are checked for print smudge, handle pull strength, and count accuracy before being packed into moisture-safe bundles for local pickup or transport dispatch.
        """.trimIndent(),
        readMinutes = 5,
        metaDescription = "Step-by-step overview of non-woven and BOPP carry bag manufacturing, proofing, printing, and quality control.",
        heroResName = "bag_brothers_garments",
        sortOrder = 6,
        createdAt = now - 30_000_000L,
        updatedAt = now - 30_000_000L
    ),
    BlogArticleEntity(
        slug = "custom-logo-printing-guide",
        title = "Custom Logo Printing: Artwork, Ink Contrast & Layout Tips",
        hindiSubtitle = "कस्टम लोगो प्रिंटिंग: सही डिज़ाइन और रंग संयोजन के टिप्स",
        category = "Design",
        summary = "Make your carry bag impossible to miss with crisp typography, high-contrast ink pairings, and balanced contact footers.",
        content = """
            A great carry bag design communicates your shop name from across a busy market street without feeling cluttered.

            1. Prioritize Contrast Over Extra Colors
            High-contrast single-color prints often look sharper and more memorable than crowded multi-color layouts. Proven winners include:
            • Deep Charcoal or Maroon ink on Marigold Yellow
            • Champagne / Metallic Gold ink on Matte Black or Emerald Green
            • Deep Navy or Crimson ink on Pure White

            2. Structure Your Bag Hierarchy
            • Centerpiece: Crest/logo icon + bold brand wordmark (largest text on the bag).
            • Middle Tagline: 1 short line stating what you sell (e.g., "A Complete Men's Wear").
            • Footer Strip: Crisp street address, 1–2 phone numbers, and Instagram handle.

            3. Provide Clean Logo Files
            Whenever possible, upload high-resolution PNG, PDF, or clear white-background logo images during order booking. Avoid blurry screenshots so curved crests and Hindi/English typography print cleanly.

            4. Balance Both Sides
            Printing the same crisp branding on both sides ensures your store remains visible regardless of which way the customer holds the bag.
        """.trimIndent(),
        readMinutes = 4,
        metaDescription = "Practical artwork, color contrast, and layout tips for custom logo carry bag printing.",
        heroResName = "bag_brothers_art",
        sortOrder = 7,
        createdAt = now - 20_000_000L,
        updatedAt = now - 20_000_000L
    ),
    BlogArticleEntity(
        slug = "how-to-choose-the-right-carry-bag",
        title = "How to Choose the Right Carry Bag for Your Business",
        hindiSubtitle = "अपने बिज़नेस के लिए सही कैरी बैग कैसे चुनें",
        category = "Buying Guide",
        summary = "A simple decision checklist matching business type, product weight, brand mood, and MOQ budget to the ideal carry bag.",
        content = """
            Selecting the ideal carry bag comes down to four practical factors: what you carry, how heavy it is, what brand impression you want to create, and your monthly order volume.

            Match Your Business Type
            • Jewellery & Ethnic Boutiques: 80–90 GSM Loop Handle non-woven in yellow, maroon, or ivory with crisp crest printing.
            • Men's & Family Garment Showrooms: 80–110 GSM Loop Handle or Matte BOPP bags in charcoal black, emerald, or vibrant retail yellow.
            • Footwear & Sports Outlets: 100–120 GSM heavy box-gusset BOPP shopping bags engineered for shoe cartons.
            • Pharmacies, Gift Counters & Photo Studios: 60–70 GSM D-Cut white or colorful bags for fast, economical daily turnover.
            • Supermarkets & Sweet Shops: Deep-gusset W-Cut or wide bottom loop bags built to keep trays and jars balanced.

            4-Point Pre-Order Checklist
            1. Measure your largest regular purchase box in inches.
            2. Pick a GSM that carries the weight comfortably with zero handle stretch.
            3. Confirm single-side vs double-side printing and exact contact details for the proof.
            4. Order a sensible MOQ batch so your cost per piece stays competitive while keeping warehouse space tidy.
        """.trimIndent(),
        readMinutes = 4,
        metaDescription = "Checklist to choose the right carry bag material, handle type, size, and GSM for any retail business.",
        heroResName = "bag_agarwal_zone",
        sortOrder = 8,
        createdAt = now - 10_000_000L,
        updatedAt = now - 10_000_000L
    )
)

fun defaultSeedPolicyPages(now: Long = System.currentTimeMillis()): List<PolicyPageEntity> = listOf(
    PolicyPageEntity(
        slug = PolicySlugs.ABOUT_US,
        title = "About Us",
        hindiTitle = "हमारे बारे में",
        summary = "Learn about Giriraj Printing Press, our exclusive focus on carry bag manufacturing & custom printing.",
        content = """
            Giriraj Printing Press specializes exclusively in manufacturing and custom printing carry bags for retail shops, boutiques, garment showrooms, footwear stores, gift studios, and commercial buyers.

            Our Core Product Lines
            We focus strictly on 10 carry bag categories: BOPP Carry Bags, Non-Woven Carry Bags, White Carry Bags, Colorful Carry Bags, Loop Handle Carry Bags, D-Cut Carry Bags, W-Cut Carry Bags, Printed Carry Bags, Customized Logo Carry Bags, and Shopping Carry Bags.

            Our Approach
            • Direct manufacturing attention to GSM consistency, seam bonding, and crisp ink registration.
            • Transparent artwork proofing before production begins.
            • Honest MOQ pricing per piece, per KG, or per 1,000 pieces.
            • Fast coordination through our built-in Order Booking portal and WhatsApp support.

            Note for Business Owner: You can update this page with your founding year, factory capacity, and team story anytime from Admin → Policy Pages Editor.
        """.trimIndent(),
        sortOrder = 1,
        updatedAt = now
    ),
    PolicyPageEntity(
        slug = PolicySlugs.CONTACT_US,
        title = "Contact Us",
        hindiTitle = "संपर्क करें",
        summary = "Reach Giriraj Printing Press for bulk carry bag quotes, custom printing proofs, and order support.",
        content = """
            Have a question about bag sizes, GSM thickness, custom logo artwork, or bulk wholesale pricing? Reach out directly using the verified contact details configured in Website Settings.

            How to Reach Us
            • WhatsApp & Call: Use the WhatsApp Enquiry button anywhere in the app to message our order desk directly with your bag specifications.
            • Order Support: Registered customers can check order status, payment updates, and history anytime inside the Orders tab.
            • Business Hours & Factory Address: [Edit in Admin → Website Settings & Policy Pages Editor with your official street address, business email, and working hours before publishing online.]

            When requesting a custom quote, please share:
            1. Bag category / handle type (Loop, D-Cut, W-Cut, or BOPP)
            2. Approximate size (Width × Height × Gusset in inches)
            3. Required GSM and base color
            4. Printing color count & quantity (MOQ)
        """.trimIndent(),
        sortOrder = 2,
        updatedAt = now
    ),
    PolicyPageEntity(
        slug = PolicySlugs.PRIVACY_POLICY,
        title = "Privacy Policy",
        hindiTitle = "गोपनीयता नीति",
        summary = "How customer mobile numbers, order details, uploaded logos, and site preferences are stored and handled.",
        content = """
            At Giriraj Printing Press, we respect your privacy. This Privacy Policy explains what information is collected when you browse our catalog, request quotes, or place carry bag orders, and how that information is used.

            1. Information We Collect
            • Account & Order Details: Mobile number, optional name, business name, delivery address, selected carry bag specifications, and order history.
            • Uploaded Artwork & Payment Proof: Custom shop logos and optional payment confirmation screenshots voluntarily selected by you through the device Photo Picker.
            • Enquiry Notes: Requirements you choose to send when requesting custom printing quotes.

            2. How Data Is Stored
            In this standalone mobile app build, customer records, orders, and preferences are stored locally on your device inside an app-private database and storage folder. When you tap WhatsApp or Instagram buttons, only the message text you initiate is passed to those external apps under their respective privacy policies.

            3. Third-Party Advertising (Google AdSense — Web Deployment)
            If our companion website publishes Google AdSense ads in the future, Google and third-party vendors may use cookies to serve ads based on prior visits. Visitors will be able to manage personalized advertising preferences through Google Ads Settings or applicable consent controls. No ad code is active unless explicitly configured and enabled by the site owner.

            4. Your Choices
            You may request updates or deletion of your customer contact details by contacting the business owner via the Contact Us page.

            Note: Review and customize this Privacy Policy with your official business email and legal jurisdiction before submitting any website for Google AdSense review.
        """.trimIndent(),
        sortOrder = 3,
        updatedAt = now
    ),
    PolicyPageEntity(
        slug = PolicySlugs.TERMS_CONDITIONS,
        title = "Terms and Conditions",
        hindiTitle = "नियम और शर्तें",
        summary = "Terms governing product estimates, custom artwork approvals, MOQ orders, and payment verification.",
        content = """
            By browsing this catalog or placing an order enquiry with Giriraj Printing Press, you agree to the following standard terms.

            1. Product Specifications & Pricing
            • Listed rates (Per Piece, Per KG, or Per 1,000 Pieces) are base estimates. Final commercial invoices may vary based on exact size, GSM, ink colors, raw material fluctuations, applicable GST, and transport charges.
            • Minor variations in fabric shade (up to standard manufacturing tolerance) or ink tone may occur across different production dye lots.

            2. Custom Printing & Artwork Approval
            • Customers are responsible for ensuring they hold rights to any logo, trademark, or text submitted for printing.
            • Always review spelling, phone numbers, and layout proofs carefully before confirming production.

            3. Order Confirmation & Payment Verification
            • Submitting a UPI transaction ID (UTR) or payment screenshot records your payment as "Submitted / Pending Verification". Production starts only after manual payment verification by the business owner.

            4. Governing Law
            [Insert your official city/state jurisdiction here in Admin → Policy Pages Editor prior to live web launch.]
        """.trimIndent(),
        sortOrder = 4,
        updatedAt = now
    ),
    PolicyPageEntity(
        slug = PolicySlugs.DISCLAIMER,
        title = "Disclaimer",
        hindiTitle = "अस्वीकरण",
        summary = "Important notes regarding carry bag photography, informational guides, pricing estimates, and third-party links.",
        content = """
            The information, product specifications, and educational carry bag guides published by Giriraj Printing Press are provided for general business reference.

            • Display & Color Accuracy: Product photos and mockups shown on screen may appear slightly lighter or darker than physical carry bags due to display calibration and lighting.
            • Rates & Availability: Estimated prices displayed on product pages are subject to confirmation at the time of final order approval and raw material availability.
            • External Links: Our catalog includes convenience links to external services such as WhatsApp and Instagram. We do not control or assume responsibility for external platforms' content or privacy practices.
            • Regional Compliance: Buyers are responsible for ensuring selected carry bag materials and GSM thicknesses comply with applicable local and state packaging regulations in their operating area.
            • Advertising Disclosure: Any area clearly labeled "Advertisement" (when enabled by the website administrator) represents third-party promotional content and is not an endorsement by Giriraj Printing Press.
        """.trimIndent(),
        sortOrder = 5,
        updatedAt = now
    ),
    PolicyPageEntity(
        slug = PolicySlugs.SHIPPING_DELIVERY,
        title = "Shipping and Delivery Policy",
        hindiTitle = "शिपिंग और डिलीवरी नीति",
        summary = "Production lead times, bundle packing, local pickup, and transport dispatch expectations for bulk orders.",
        content = """
            Every custom-printed carry bag order is produced to specification after proof approval and payment confirmation.

            1. Typical Production Timeline
            • Plain / ready-stock bags: Generally dispatched faster depending on available colors and sizes.
            • Custom logo-printed bags: Typically prepared within the timeframe communicated during order confirmation based on batch size and print complexity.

            2. Packing & Dispatch
            Finished carry bags are counted, quality-checked, and packed in protective bundles or sacks suitable for local pickup or third-party transport/courier dispatch.

            3. Delivery Charges & Timelines
            Freight/transport charges are borne as agreed on the final quotation. Transit duration depends on the destination city and chosen transporter. Always provide a complete street address, landmark, city, and PIN code when booking.

            4. Inspection Upon Receipt
            Please check bundle counts and outer packaging promptly upon delivery and contact us via WhatsApp or the Orders desk with photos if any transit damage is noticed.
        """.trimIndent(),
        sortOrder = 6,
        updatedAt = now
    ),
    PolicyPageEntity(
        slug = PolicySlugs.RETURN_CANCELLATION,
        title = "Return and Cancellation Policy",
        hindiTitle = "रिटर्न और कैंसिलेशन नीति",
        summary = "Policies covering custom-printed bag cancellations, printing defect review, and resolution timelines.",
        content = """
            Because custom-printed carry bags carry your specific business name, logo, and contact details, they cannot be resold to other customers once production has started.

            1. Order Cancellations
            • Cancellation requests made BEFORE fabric cutting and printing begin may be accommodated upon confirmation with our order desk.
            • Once custom printing or plate/screen preparation has started, orders generally cannot be cancelled.

            2. Damaged or Misprinted Orders
            If an order arrives with a verified printing error caused by us (different from the approved proof), wrong bag size, or significant manufacturing defect, please contact us promptly with clear photos and your Order ID (e.g., GPP-XXXX). Verified issues will be reviewed fairly for reprint or appropriate adjustment.

            3. Non-Returnable Scenarios
            • Errors approved in the final digital proof by the customer (such as spelling, phone number, or address mistakes).
            • Minor shade variations within standard dye-lot tolerances.
            • Unused custom bags returned due to a change in store branding after delivery.

            Owner Note: Add your specific refund/replacement window (e.g., 48 hours / 7 days) and contact email in Admin → Policy Pages Editor.
        """.trimIndent(),
        sortOrder = 7,
        updatedAt = now
    )
)
