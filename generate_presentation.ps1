# PowerShell Script to Generate Helios Expense Tracker Presentation (.pptx)
# Uses Microsoft PowerPoint COM Automation

$ErrorActionPreference = "Stop"

try {
    Write-Host "Initializing Microsoft PowerPoint COM..."
    $ppt = New-Object -ComObject PowerPoint.Application
    
    # Create Presentation (0 = Without Window initially)
    $pres = $ppt.Presentations.Add(0)
    
    # 16:9 Widescreen (960 x 540 points)
    $pres.PageSetup.SlideWidth = 960
    $pres.PageSetup.SlideHeight = 540
    
    # Color Constants (BGR format for Office COM)
    # RGB(R, G, B) = R + (G * 256) + (B * 65536)
    function To-BGR ($r, $g, $b) {
        return ($r + ($g * 256) + ($b * 65536))
    }
    
    $C_BG        = To-BGR 13 11 16       # #0D0B10
    $C_CARD      = To-BGR 26 22 37       # #1A1625
    $C_CARD_ALT  = To-BGR 35 29 50       # #231D32
    $C_BORDER    = To-BGR 58 48 80       # #3A3050
    $C_PURPLE    = To-BGR 124 77 255     # #7C4DFF
    $C_MAGENTA   = To-BGR 181 101 216    # #B565D8
    $C_GREEN     = To-BGR 0 230 118      # #00E676
    $C_AMBER     = To-BGR 255 183 77     # #FFB74D
    $C_CORAL     = To-BGR 255 82 82      # #FF5252
    $C_TEXT      = To-BGR 255 255 255    # #FFFFFF
    $C_MUTED     = To-BGR 160 152 181    # #A098B5
    $C_SUBTLE    = To-BGR 115 107 135    # #736B87

    function Add-HeliosSlide ($title, $categoryTag) {
        $slide = $pres.Slides.Add($pres.Slides.Count + 1, 12) # 12 = ppLayoutBlank
        $slide.FollowMasterBackground = 0
        $slide.Background.Fill.Solid()
        $slide.Background.Fill.ForeColor.RGB = $C_BG
        
        # Subtle top accent bar (gradient illusion with purple line)
        $line = $slide.Shapes.AddShape(1, 0, 0, 960, 3) # 1 = msoShapeRectangle
        $line.Fill.Solid()
        $line.Fill.ForeColor.RGB = $C_PURPLE
        $line.Line.Visible = 0
        
        if ($categoryTag) {
            # Category Pill
            $pill = $slide.Shapes.AddShape(5, 50, 24, 180, 24) # 5 = msoShapeRoundedRectangle
            $pill.Fill.Solid()
            $pill.Fill.ForeColor.RGB = $C_CARD
            $pill.Line.Visible = 1
            $pill.Line.ForeColor.RGB = $C_PURPLE
            $pill.Line.Weight = 1
            $tr = $pill.TextFrame.TextRange
            $tr.Text = $categoryTag.ToUpper()
            $tr.Font.Name = "Segoe UI Semibold"
            $tr.Font.Size = 10
            $tr.Font.Color.RGB = $C_MAGENTA
            $pill.TextFrame.MarginLeft = 10
            $pill.TextFrame.MarginRight = 10
            $pill.TextFrame.MarginTop = 2
            $pill.TextFrame.MarginBottom = 2
        }
        
        if ($title) {
            $tb = $slide.Shapes.AddTextbox(1, 50, 52, 860, 44)
            $tr = $tb.TextFrame.TextRange
            $tr.Text = $title
            $tr.Font.Name = "Segoe UI"
            $tr.Font.Bold = -1
            $tr.Font.Size = 24
            $tr.Font.Color.RGB = $C_TEXT
            $tb.TextFrame.MarginLeft = 0
            $tb.TextFrame.MarginTop = 0
        }
        
        # Slide Number in corner
        $sn = $slide.Shapes.AddTextbox(1, 880, 505, 50, 25)
        $sntr = $sn.TextFrame.TextRange
        $sntr.Text = "{0:D2}" -f $pres.Slides.Count
        $sntr.Font.Name = "Segoe UI"
        $sntr.Font.Size = 11
        $sntr.Font.Color.RGB = $C_SUBTLE
        
        # Footer Branding
        $brand = $slide.Shapes.AddTextbox(1, 50, 505, 300, 25)
        $btr = $brand.TextFrame.TextRange
        $btr.Text = "HELIOS EXPENSE TRACKER • FINTECH & AI"
        $btr.Font.Name = "Segoe UI"
        $btr.Font.Size = 10
        $btr.Font.Color.RGB = $C_SUBTLE
        
        return $slide
    }

    function Add-Card ($slide, $left, $top, $width, $height, $bg = $C_CARD, $borderColor = $C_BORDER) {
        $card = $slide.Shapes.AddShape(5, $left, $top, $width, $height) # 5 = msoShapeRoundedRectangle
        $card.Fill.Solid()
        $card.Fill.ForeColor.RGB = $bg
        $card.Line.Visible = 1
        $card.Line.ForeColor.RGB = $borderColor
        $card.Line.Weight = 1.2
        return $card
    }

    # ==========================================
    # SLIDE 1: TITLE SLIDE
    # ==========================================
    Write-Host "Creating Slide 1: Title Slide..."
    $s1 = $pres.Slides.Add(1, 12)
    $s1.FollowMasterBackground = 0
    $s1.Background.Fill.Solid()
    $s1.Background.Fill.ForeColor.RGB = $C_BG
    
    # Top accent line
    $line1 = $s1.Shapes.AddShape(1, 0, 0, 960, 4)
    $line1.Fill.Solid()
    $line1.Fill.ForeColor.RGB = $C_PURPLE
    $line1.Line.Visible = 0

    # Tag Badge
    $t1 = $s1.Shapes.AddShape(5, 50, 80, 310, 30)
    $t1.Fill.Solid()
    $t1.Fill.ForeColor.RGB = $C_CARD
    $t1.Line.ForeColor.RGB = $C_PURPLE
    $t1.Line.Weight = 1
    $tr1 = $t1.TextFrame.TextRange
    $tr1.Text = "✦ DESKTOP FINTECH & AI INTELLIGENCE"
    $tr1.Font.Name = "Segoe UI Semibold"
    $tr1.Font.Size = 11
    $tr1.Font.Color.RGB = $C_MAGENTA

    # Main Title
    $titleBox = $s1.Shapes.AddTextbox(1, 50, 125, 860, 80)
    $trTitle = $titleBox.TextFrame.TextRange
    $trTitle.Text = "Helios Expense Tracker"
    $trTitle.Font.Name = "Segoe UI"
    $trTitle.Font.Bold = -1
    $trTitle.Font.Size = 44
    $trTitle.Font.Color.RGB = $C_TEXT

    # Subtitle
    $subBox = $s1.Shapes.AddTextbox(1, 50, 210, 860, 50)
    $trSub = $subBox.TextFrame.TextRange
    $trSub.Text = "A high-performance desktop financial dashboard in Java Swing featuring luxury dark aesthetics, 60 FPS motion physics, and Dual-Mode AI."
    $trSub.Font.Name = "Segoe UI"
    $trSub.Font.Size = 16
    $trSub.Font.Color.RGB = $C_MUTED

    # 4 Tech Metadata Cards at Bottom
    $mCards = @(
        @{ Title = "CORE PLATFORM"; Val = "Java 17 • Swing • Java2D"; Sub = "Zero External UI Dependencies"; Color = $C_PURPLE },
        @{ Title = "AI INTELLIGENCE"; Val = "Gemini 1.5 + Offline Engine"; Sub = "Local Analytics & Cloud Reasoning"; Color = $C_MAGENTA },
        @{ Title = "DATA PERSISTENCE"; Val = "SQLite Embedded Database"; Sub = "Canonical Path & ACID Safety"; Color = $C_GREEN },
        @{ Title = "VISUAL DESIGN"; Val = "Helios Dark Fintech Theme"; Sub = "60 FPS Eased Motion Engine"; Color = $C_AMBER }
    )

    for ($i = 0; $i -lt 4; $i++) {
        $cLeft = 50 + ($i * 218)
        $item = $mCards[$i]
        $c = Add-Card $s1 $cLeft 290 206 180 $C_CARD $C_BORDER
        
        # Accent indicator
        $dot = $s1.Shapes.AddShape(5, $cLeft + 16, 308, 12, 12)
        $dot.Fill.Solid()
        $dot.Fill.ForeColor.RGB = $item.Color
        $dot.Line.Visible = 0
        
        $tbHead = $s1.Shapes.AddTextbox(1, $cLeft + 34, 304, 160, 22)
        $tbHead.TextFrame.TextRange.Text = $item.Title
        $tbHead.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
        $tbHead.TextFrame.TextRange.Font.Size = 10
        $tbHead.TextFrame.TextRange.Font.Color.RGB = $item.Color
        
        $tbVal = $s1.Shapes.AddTextbox(1, $cLeft + 16, 335, 174, 55)
        $tbVal.TextFrame.WordWrap = -1
        $tbVal.TextFrame.TextRange.Text = $item.Val
        $tbVal.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbVal.TextFrame.TextRange.Font.Bold = -1
        $tbVal.TextFrame.TextRange.Font.Size = 13
        $tbVal.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbSub = $s1.Shapes.AddTextbox(1, $cLeft + 16, 405, 174, 50)
        $tbSub.TextFrame.WordWrap = -1
        $tbSub.TextFrame.TextRange.Text = $item.Sub
        $tbSub.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbSub.TextFrame.TextRange.Font.Size = 11
        $tbSub.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # ==========================================
    # SLIDE 2: EXECUTIVE SUMMARY & PROBLEM
    # ==========================================
    Write-Host "Creating Slide 2: Executive Summary..."
    $s2 = Add-HeliosSlide "Executive Summary & Problem Statement" "PROBLEM & SOLUTION"
    
    # Left Card: The Problem
    $cardP = Add-Card $s2 50 110 415 370 $C_CARD $C_BORDER
    $tbPTitle = $s2.Shapes.AddTextbox(1, 75, 130, 365, 30)
    $tbPTitle.TextFrame.TextRange.Text = "The Legacy Desktop Problem"
    $tbPTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbPTitle.TextFrame.TextRange.Font.Bold = -1
    $tbPTitle.TextFrame.TextRange.Font.Size = 18
    $tbPTitle.TextFrame.TextRange.Font.Color.RGB = $C_CORAL
    
    $pPoints = @(
        "Dated Visuals: Traditional desktop accounting tools look like 1990s gray-box spreadsheets with harsh contrast and no visual hierarchy.",
        "Jarring Transitions: Static screens snap without animation, creating a mechanical and uninspired user experience.",
        "Tedious Receipt Entry: Every purchase requires navigating rigid multi-field forms, date pickers, and category dropdowns.",
        "Lack of Proactive Intelligence: Systems merely store data; they don't audit burn rates, detect budget risks, or offer actionable savings advice."
    )
    $tbPBody = $s2.Shapes.AddTextbox(1, 75, 175, 365, 280)
    $tbPBody.TextFrame.WordWrap = -1
    $tbPBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $pPoints)
    $tbPBody.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbPBody.TextFrame.TextRange.Font.Size = 12
    $tbPBody.TextFrame.TextRange.Font.Color.RGB = $C_MUTED

    # Right Card: The Helios Solution
    $cardS = Add-Card $s2 495 110 415 370 $C_CARD_ALT $C_PURPLE
    $tbSTitle = $s2.Shapes.AddTextbox(1, 520, 130, 365, 30)
    $tbSTitle.TextFrame.TextRange.Text = "The Helios Modern Solution"
    $tbSTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbSTitle.TextFrame.TextRange.Font.Bold = -1
    $tbSTitle.TextFrame.TextRange.Font.Size = 18
    $tbSTitle.TextFrame.TextRange.Font.Color.RGB = $C_GREEN
    
    $sPoints = @(
        "Luxury Dark Fintech: Custom-painted charcoal canvas (#0D0B10 to #1A1720) with soft purple ambient glows and 18px rounded cards.",
        "60 FPS Motion Physics: Eased number rollups, slide-and-fade panel navigation, and dynamic color-shifting progress bars.",
        "Natural Language Quick Add: Users type freeform phrases ('Spent $45 on dinner yesterday with card') and AI parses structured records instantly.",
        "Dual-Mode Financial AI: Zero-setup offline financial health engine paired with optional Google Gemini 1.5 Flash cloud reasoning."
    )
    $tbSBody = $s2.Shapes.AddTextbox(1, 520, 175, 365, 280)
    $tbSBody.TextFrame.WordWrap = -1
    $tbSBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $sPoints)
    $tbSBody.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbSBody.TextFrame.TextRange.Font.Size = 12
    $tbSBody.TextFrame.TextRange.Font.Color.RGB = $C_TEXT

    # ==========================================
    # SLIDE 3: VISUAL DESIGN & FINTECH THEME
    # ==========================================
    Write-Host "Creating Slide 3: Visual Design..."
    $s3 = Add-HeliosSlide "Visual Design System: Helios Dark Fintech" "DESIGN ARCHITECTURE"
    
    $cols3 = @(
        @{
            Tag = "COLOR & ATMOSPHERE"; Color = $C_PURPLE;
            Title = "Dark Charcoal Gradient";
            Bullets = @(
                "Base canvas blends deep #0D0B10 into #1A1720.",
                "Java2D paints soft ambient purple/magenta radial glows (#7C4DFF & #B565D8).",
                "High-contrast color accents guide user attention without visual clutter.",
                "Subtle purple gradient active indicator pills in the navigation sidebar."
            )
        },
        @{
            Tag = "CARD ARCHITECTURE"; Color = $C_MAGENTA;
            Title = "Multi-Layered Drop Shadows";
            Bullets = @(
                "Custom CardPanel extending JPanel using Graphics2D and RoundRectangle2D.",
                "Consistent 18px corner radius across all dashboard surfaces.",
                "4-stage semi-transparent drop shadow rings simulate realistic elevation.",
                "Dynamic border glow and background interpolation on mouse hover."
            )
        },
        @{
            Tag = "TYPOGRAPHY & ICONS"; Color = $C_GREEN;
            Title = "High-DPI Clean Typography";
            Bullets = @(
                "Segoe UI / Inter typography hierarchy configured in ThemeFonts.",
                "Subtle font weights for labels (11pt), clear body (13pt), and bold KPIs (22-26pt).",
                "Custom geometric vector icons rendered directly with anti-aliased Java2D paths.",
                "Interactive notification bell, unread badge, and user avatar with status ring."
            )
        }
    )

    for ($i = 0; $i -lt 3; $i++) {
        $cLeft = 50 + ($i * 295)
        $item = $cols3[$i]
        $c = Add-Card $s3 $cLeft 110 275 370 $C_CARD $C_BORDER
        
        $tbTag = $s3.Shapes.AddTextbox(1, $cLeft + 20, 130, 235, 20)
        $tbTag.TextFrame.TextRange.Text = $item.Tag
        $tbTag.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
        $tbTag.TextFrame.TextRange.Font.Size = 10
        $tbTag.TextFrame.TextRange.Font.Color.RGB = $item.Color
        
        $tbTitle = $s3.Shapes.AddTextbox(1, $cLeft + 20, 155, 235, 30)
        $tbTitle.TextFrame.TextRange.Text = $item.Title
        $tbTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbTitle.TextFrame.TextRange.Font.Bold = -1
        $tbTitle.TextFrame.TextRange.Font.Size = 16
        $tbTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbBody = $s3.Shapes.AddTextbox(1, $cLeft + 20, 200, 235, 260)
        $tbBody.TextFrame.WordWrap = -1
        $tbBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $item.Bullets)
        $tbBody.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbBody.TextFrame.TextRange.Font.Size = 11.5
        $tbBody.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # ==========================================
    # SLIDE 4: ANIMATION ENGINE & 60 FPS MOTION
    # ==========================================
    Write-Host "Creating Slide 4: Animation Engine..."
    $s4 = Add-HeliosSlide "Animation Physics: Eased 60 FPS Engine" "MOTION ENGINEERING"
    
    # Top Formula Banner
    $banner = Add-Card $s4 50 105 860 65 $C_CARD_ALT $C_PURPLE
    $tbFormula = $s4.Shapes.AddTextbox(1, 70, 115, 820, 45)
    $tbFormula.TextFrame.TextRange.Text = "Mathematical Easing Formula:  f(t) = 1 - (1 - t)³   [Ease-Out Cubic]"
    $tbFormula.TextFrame.TextRange.Font.Name = "Consolas"
    $tbFormula.TextFrame.TextRange.Font.Bold = -1
    $tbFormula.TextFrame.TextRange.Font.Size = 16
    $tbFormula.TextFrame.TextRange.Font.Color.RGB = $C_MAGENTA
    
    $tbFormulaDesc = $s4.Shapes.AddTextbox(1, 70, 142, 820, 25)
    $tbFormulaDesc.TextFrame.TextRange.Text = "Interpolates values on the Event Dispatch Thread at 16ms intervals (~60 FPS) with rapid acceleration and smooth mechanical damping."
    $tbFormulaDesc.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbFormulaDesc.TextFrame.TextRange.Font.Size = 11
    $tbFormulaDesc.TextFrame.TextRange.Font.Color.RGB = $C_MUTED

    $animCards = @(
        @{ Title = "Animated Counter Roll"; Icon = "01"; Desc = "AnimatedCounterLabel rolls numbers from previous balance to target value over 750ms whenever data refreshes." },
        @{ Title = "Slide + Alpha Transition"; Icon = "02"; Desc = "SlideTransitionPanel snapshots outgoing views, sliding incoming panels +25px with synchronized alpha cross-fading." },
        @{ Title = "Dynamic Color Morphing"; Icon = "03"; Desc = "CustomProgressBar dynamically transitions fill colors: Green (<70%) -> Amber (70-90%) -> Coral Red (>90% Overbudget)." },
        @{ Title = "Progressive Line Reveal"; Icon = "04"; Desc = "AnalysisView progressively renders spending curve data points sequentially across time for an engaging line-draw effect." }
    )

    for ($i = 0; $i -lt 4; $i++) {
        $row = [math]::Floor($i / 2)
        $col = $i % 2
        $cLeft = 50 + ($col * 440)
        $cTop = 185 + ($row * 145)
        $c = Add-Card $s4 $cLeft $cTop 420 130 $C_CARD $C_BORDER
        
        # Badge
        $b = $s4.Shapes.AddShape(5, $cLeft + 16, $cTop + 16, 28, 24)
        $b.Fill.Solid()
        $b.Fill.ForeColor.RGB = $C_CARD_ALT
        $b.Line.ForeColor.RGB = $C_PURPLE
        $b.TextFrame.TextRange.Text = $animCards[$i].Icon
        $b.TextFrame.TextRange.Font.Name = "Segoe UI Bold"
        $b.TextFrame.TextRange.Font.Size = 11
        $b.TextFrame.TextRange.Font.Color.RGB = $C_MAGENTA
        
        $tbT = $s4.Shapes.AddTextbox(1, $cLeft + 54, $cTop + 16, 350, 25)
        $tbT.TextFrame.TextRange.Text = $animCards[$i].Title
        $tbT.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbT.TextFrame.TextRange.Font.Bold = -1
        $tbT.TextFrame.TextRange.Font.Size = 14
        $tbT.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbD = $s4.Shapes.AddTextbox(1, $cLeft + 16, $cTop + 50, 388, 70)
        $tbD.TextFrame.WordWrap = -1
        $tbD.TextFrame.TextRange.Text = $animCards[$i].Desc
        $tbD.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbD.TextFrame.TextRange.Font.Size = 11.5
        $tbD.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # ==========================================
    # SLIDE 5: CORE FINANCIAL MODULES
    # ==========================================
    Write-Host "Creating Slide 5: Core Modules..."
    $s5 = Add-HeliosSlide "Core Financial Modules: End-to-End Suite" "FUNCTIONAL SUITE"
    
    $modules = @(
        @{ Name = "Dashboard"; Desc = "Total Balance, Monthly Income & Expenses, Savings Rate counters, Spending Trajectory chart, and Category Donut."; Tag = "CENTRAL HUB"; Color = $C_PURPLE },
        @{ Name = "Transactions"; Desc = "Full CRUD operations, real-time live search, category and type filtering, and one-click CSV export."; Tag = "LEDGER"; Color = $C_MAGENTA },
        @{ Name = "Categories"; Desc = "Pre-seeded color-coded categories, monthly outflow meters, and dynamic custom category creation."; Tag = "CLASSIFICATION"; Color = $C_GREEN },
        @{ Name = "Budget Monitor"; Desc = "Monthly spending caps per category with 3-stage dynamic progress bars and instant overspending alert banners."; Tag = "SAFEGUARDS"; Color = $C_AMBER },
        @{ Name = "Analysis"; Desc = "JFreeChart visualizer with progressive line chart, category donut breakdown, and income vs expense comparisons (3M/6M/1Y)."; Tag = "ANALYTICS"; Color = $C_PURPLE },
        @{ Name = "Reports & Export"; Desc = "Auto-generated month-end review, health scoring, MoM deltas, and one-click export to PDF (OpenPDF) or PNG."; Tag = "EXPORTS"; Color = $C_MAGENTA }
    )

    for ($i = 0; $i -lt 6; $i++) {
        $row = [math]::Floor($i / 3)
        $col = $i % 3
        $cLeft = 50 + ($col * 295)
        $cTop = 110 + ($row * 185)
        $c = Add-Card $s5 $cLeft $cTop 275 170 $C_CARD $C_BORDER
        
        $tbTag = $s5.Shapes.AddTextbox(1, $cLeft + 16, $cTop + 14, 240, 20)
        $tbTag.TextFrame.TextRange.Text = $modules[$i].Tag
        $tbTag.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
        $tbTag.TextFrame.TextRange.Font.Size = 9.5
        $tbTag.TextFrame.TextRange.Font.Color.RGB = $modules[$i].Color
        
        $tbTitle = $s5.Shapes.AddTextbox(1, $cLeft + 16, $cTop + 35, 240, 26)
        $tbTitle.TextFrame.TextRange.Text = $modules[$i].Name
        $tbTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbTitle.TextFrame.TextRange.Font.Bold = -1
        $tbTitle.TextFrame.TextRange.Font.Size = 15
        $tbTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbDesc = $s5.Shapes.AddTextbox(1, $cLeft + 16, $cTop + 65, 240, 95)
        $tbDesc.TextFrame.WordWrap = -1
        $tbDesc.TextFrame.TextRange.Text = $modules[$i].Desc
        $tbDesc.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbDesc.TextFrame.TextRange.Font.Size = 11
        $tbDesc.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # ==========================================
    # SLIDE 6: DUAL-MODE AI ARCHITECTURE
    # ==========================================
    Write-Host "Creating Slide 6: Dual-Mode AI..."
    $s6 = Add-HeliosSlide "AI Intelligence: Dual-Mode Architecture" "HYBRID AI ENGINE"
    
    # Left Box: Offline Engine
    $cardOff = Add-Card $s6 50 110 415 370 $C_CARD_ALT $C_PURPLE
    $tbOffTag = $s6.Shapes.AddTextbox(1, 75, 125, 365, 22)
    $tbOffTag.TextFrame.TextRange.Text = "MODE 1: DEFAULT (ZERO SETUP)"
    $tbOffTag.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
    $tbOffTag.TextFrame.TextRange.Font.Size = 10
    $tbOffTag.TextFrame.TextRange.Font.Color.RGB = $C_MAGENTA
    
    $tbOffTitle = $s6.Shapes.AddTextbox(1, 75, 148, 365, 30)
    $tbOffTitle.TextFrame.TextRange.Text = "Offline Helios Intelligence"
    $tbOffTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbOffTitle.TextFrame.TextRange.Font.Bold = -1
    $tbOffTitle.TextFrame.TextRange.Font.Size = 18
    $tbOffTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
    
    $offBullets = @(
        "Zero API Key & 100% Offline: Works immediately out of the box with no internet connection required.",
        "Local Ledger Analytics: Direct SQL aggregation evaluates cashflows, burn rates, and savings percentages.",
        "Anomaly & Budget Detection: Scans transactions to identify out-of-norm category spending spikes and overbudget conditions.",
        "Actionable Savings Roadmaps: Analyzes discretionary spend to answer questions like 'Where can I save $200 next month?'.",
        "Executive Health Audit: Generates automated financial health grades (A/B/C) and tailored gameplans."
    )
    $tbOffBody = $s6.Shapes.AddTextbox(1, 75, 190, 365, 275)
    $tbOffBody.TextFrame.WordWrap = -1
    $tbOffBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $offBullets)
    $tbOffBody.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbOffBody.TextFrame.TextRange.Font.Size = 11.5
    $tbOffBody.TextFrame.TextRange.Font.Color.RGB = $C_MUTED

    # Right Box: Cloud Gemini Engine
    $cardCloud = Add-Card $s6 495 110 415 370 $C_CARD $C_BORDER
    $tbCloudTag = $s6.Shapes.AddTextbox(1, 520, 125, 365, 22)
    $tbCloudTag.TextFrame.TextRange.Text = "MODE 2: OPTIONAL CLOUD UPGRADE"
    $tbCloudTag.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
    $tbCloudTag.TextFrame.TextRange.Font.Size = 10
    $tbCloudTag.TextFrame.TextRange.Font.Color.RGB = $C_GREEN
    
    $tbCloudTitle = $s6.Shapes.AddTextbox(1, 520, 148, 365, 30)
    $tbCloudTitle.TextFrame.TextRange.Text = "Google Gemini 1.5 Flash"
    $tbCloudTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbCloudTitle.TextFrame.TextRange.Font.Bold = -1
    $tbCloudTitle.TextFrame.TextRange.Font.Size = 18
    $tbCloudTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
    
    $cloudBullets = @(
        "Zero External Dependencies: Built using Java 17 native java.net.http.HttpClient with zero heavy frameworks.",
        "Settings Configuration: Add or update your Gemini API key anytime with a built-in 'Test Connection' ping.",
        "Context-Aware Prompts: Automatically packages monthly summaries, budget limits, and recent transactions safely.",
        "Deep Conversational Reasoning: Enables nuanced multi-turn financial advisory conversations and tax/debt strategies.",
        "Graceful Fallback: Seamlessly falls back to the Offline Intelligence Engine if offline or if key is invalid."
    )
    $tbCloudBody = $s6.Shapes.AddTextbox(1, 520, 190, 365, 275)
    $tbCloudBody.TextFrame.WordWrap = -1
    $tbCloudBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $cloudBullets)
    $tbCloudBody.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbCloudBody.TextFrame.TextRange.Font.Size = 11.5
    $tbCloudBody.TextFrame.TextRange.Font.Color.RGB = $C_MUTED

    # ==========================================
    # SLIDE 7: NATURAL LANGUAGE QUICK ADD
    # ==========================================
    Write-Host "Creating Slide 7: Quick Add NLP..."
    $s7 = Add-HeliosSlide "Natural Language Entry: Quick Add with AI" "FINANCIAL NLP"
    
    # Input Example Banner
    $banner7 = Add-Card $s7 50 105 860 65 $C_CARD_ALT $C_PURPLE
    $tbExHead = $s7.Shapes.AddTextbox(1, 70, 114, 820, 20)
    $tbExHead.TextFrame.TextRange.Text = "USER NATURAL LANGUAGE INPUT (DASHBOARD BAR):"
    $tbExHead.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
    $tbExHead.TextFrame.TextRange.Font.Size = 10
    $tbExHead.TextFrame.TextRange.Font.Color.RGB = $C_MAGENTA
    
    $tbExText = $s7.Shapes.AddTextbox(1, 70, 134, 820, 32)
    $tbExText.TextFrame.TextRange.Text = '"Spent $45.50 on dinner at Olive Garden yesterday with credit card"'
    $tbExText.TextFrame.TextRange.Font.Name = "Consolas"
    $tbExText.TextFrame.TextRange.Font.Bold = -1
    $tbExText.TextFrame.TextRange.Font.Size = 15
    $tbExText.TextFrame.TextRange.Font.Color.RGB = $C_GREEN

    # 4 NLP Extraction Steps
    $nlpSteps = @(
        @{ Step = "01"; Name = "Amount & Type Extraction"; Val = "$45.50  •  EXPENSE"; Desc = "Regex filters detect currency patterns and infer whether the flow is an expense or incoming income." },
        @{ Step = "02"; Name = "Semantic Category Match"; Val = "Food & Dining"; Desc = "Keyword dictionary and category tokenizers map words like 'dinner' or 'Olive Garden' to database categories." },
        @{ Step = "03"; Name = "Relative Date Parsing"; Val = "Yesterday (2026-09-08)"; Desc = "Translates relative time terms ('yesterday', 'today', 'last week') into precise ISO-8601 LocalDate instances." },
        @{ Step = "04"; Name = "Payment & Notes Extraction"; Val = "Credit Card • Olive Garden"; Desc = "Identifies payment methods ('credit card', 'cash', 'transfer') and generates clean transaction notes." }
    )

    for ($i = 0; $i -lt 4; $i++) {
        $cLeft = 50 + ($i * 218)
        $item = $nlpSteps[$i]
        $c = Add-Card $s7 $cLeft 185 206 295 $C_CARD $C_BORDER
        
        $b = $s7.Shapes.AddShape(5, $cLeft + 16, 200, 28, 22)
        $b.Fill.Solid()
        $b.Fill.ForeColor.RGB = $C_CARD_ALT
        $b.Line.ForeColor.RGB = $C_PURPLE
        $b.TextFrame.TextRange.Text = $item.Step
        $b.TextFrame.TextRange.Font.Name = "Segoe UI Bold"
        $b.TextFrame.TextRange.Font.Size = 10
        $b.TextFrame.TextRange.Font.Color.RGB = $C_MAGENTA
        
        $tbTitle = $s7.Shapes.AddTextbox(1, $cLeft + 16, 230, 174, 40)
        $tbTitle.TextFrame.WordWrap = -1
        $tbTitle.TextFrame.TextRange.Text = $item.Name
        $tbTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbTitle.TextFrame.TextRange.Font.Bold = -1
        $tbTitle.TextFrame.TextRange.Font.Size = 12
        $tbTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbVal = $s7.Shapes.AddTextbox(1, $cLeft + 16, 275, 174, 45)
        $tbVal.TextFrame.WordWrap = -1
        $tbVal.TextFrame.TextRange.Text = $item.Val
        $tbVal.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
        $tbVal.TextFrame.TextRange.Font.Size = 11.5
        $tbVal.TextFrame.TextRange.Font.Color.RGB = $C_GREEN
        
        $tbDesc = $s7.Shapes.AddTextbox(1, $cLeft + 16, 325, 174, 140)
        $tbDesc.TextFrame.WordWrap = -1
        $tbDesc.TextFrame.TextRange.Text = $item.Desc
        $tbDesc.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbDesc.TextFrame.TextRange.Font.Size = 11
        $tbDesc.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # ==========================================
    # SLIDE 8: DATABASE ARCHITECTURE & PERSISTENCE
    # ==========================================
    Write-Host "Creating Slide 8: Database & Persistence..."
    $s8 = Add-HeliosSlide "Data Architecture: Canonical SQLite Persistence" "DATA LAYER"
    
    $dbCols = @(
        @{
            Tag = "RELATIONAL SCHEMA"; Color = $C_PURPLE;
            Title = "SQLite Embedded Database";
            Bullets = @(
                "Tables: categories, transactions, budgets, settings.",
                "Foreign key constraints enforce category integrity on all transactions.",
                "Indexes on date and category columns optimize high-volume queries.",
                "Lightweight embedded engine: zero installation, pure local file."
            )
        },
        @{
            Tag = "CANONICAL RESOLUTION"; Color = $C_GREEN;
            Title = "Permanent Persistence Fix";
            Bullets = @(
                "Prevents relative path drift across different launch environments.",
                "Uses CodeSource URL reflection to anchor the database permanently to the project directory.",
                "Edits, additions, and settings are 100% preserved whether launched from VS Code, BAT, or VBS.",
                "Automatic SQLite commit validation verified by unit tests."
            )
        },
        @{
            Tag = "SEEDING & RESEEDING"; Color = $C_AMBER;
            Title = "Realistic Demo Sandbox";
            Bullets = @(
                "Auto-populates realistic multi-category transactions on first run.",
                "Pre-configures realistic budgets for Food, Housing, Shopping, and Transport.",
                "Includes Reset Demo Data feature in Settings for instant sandbox replenishment.",
                "Dynamic multi-currency support (USD, EUR, GBP, INR, JPY)."
            )
        }
    )

    for ($i = 0; $i -lt 3; $i++) {
        $cLeft = 50 + ($i * 295)
        $item = $dbCols[$i]
        $c = Add-Card $s8 $cLeft 110 275 370 $C_CARD $C_BORDER
        
        $tbTag = $s8.Shapes.AddTextbox(1, $cLeft + 20, 130, 235, 20)
        $tbTag.TextFrame.TextRange.Text = $item.Tag
        $tbTag.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
        $tbTag.TextFrame.TextRange.Font.Size = 10
        $tbTag.TextFrame.TextRange.Font.Color.RGB = $item.Color
        
        $tbTitle = $s8.Shapes.AddTextbox(1, $cLeft + 20, 155, 235, 30)
        $tbTitle.TextFrame.TextRange.Text = $item.Title
        $tbTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbTitle.TextFrame.TextRange.Font.Bold = -1
        $tbTitle.TextFrame.TextRange.Font.Size = 16
        $tbTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbBody = $s8.Shapes.AddTextbox(1, $cLeft + 20, 200, 235, 260)
        $tbBody.TextFrame.WordWrap = -1
        $tbBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $item.Bullets)
        $tbBody.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbBody.TextFrame.TextRange.Font.Size = 11.5
        $tbBody.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # ==========================================
    # SLIDE 9: DEPLOYMENT & LAUNCHERS
    # ==========================================
    Write-Host "Creating Slide 9: Deployment..."
    $s9 = Add-HeliosSlide "Execution Options: Standalone & Developer Modes" "PACKAGING"
    
    $launchers = @(
        @{
            Badge = "RECOMMENDED FOR USERS"; Color = $C_GREEN;
            Title = "run-silent.vbs Launcher";
            Bullets = @(
                "Windows VBScript launcher.",
                "Executes the Fat JAR silently in the background.",
                "Opens the dark desktop app instantly with NO console/terminal window.",
                "Double-click and run from Windows Explorer."
            )
        },
        @{
            Badge = "PORTABLE EXECUTABLE"; Color = $C_PURPLE;
            Title = "Maven Shade Fat JAR";
            Bullets = @(
                "Packaged into target/expense-tracker-1.0.0.jar.",
                "Bundles SQLite JDBC, JFreeChart, and OpenPDF inside a single runnable artifact.",
                "Run with java -jar or double-click run.bat for full console output.",
                "Zero installation required on any Java 17+ system."
            )
        },
        @{
            Badge = "DEVELOPER ENVIRONMENT"; Color = $C_AMBER;
            Title = "VS Code Java Pack";
            Bullets = @(
                "Full integration with Extension Pack for Java.",
                "Pre-configured .vscode/launch.json and settings.json.",
                "Press F5 for instant debugging and live profiling.",
                "Supports standard mvn exec:java and mvn test workflows."
            )
        }
    )

    for ($i = 0; $i -lt 3; $i++) {
        $cLeft = 50 + ($i * 295)
        $item = $launchers[$i]
        $c = Add-Card $s9 $cLeft 110 275 370 $C_CARD $C_BORDER
        
        $tbBadge = $s9.Shapes.AddTextbox(1, $cLeft + 20, 130, 235, 20)
        $tbBadge.TextFrame.TextRange.Text = $item.Badge
        $tbBadge.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
        $tbBadge.TextFrame.TextRange.Font.Size = 9.5
        $tbBadge.TextFrame.TextRange.Font.Color.RGB = $item.Color
        
        $tbTitle = $s9.Shapes.AddTextbox(1, $cLeft + 20, 155, 235, 30)
        $tbTitle.TextFrame.TextRange.Text = $item.Title
        $tbTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbTitle.TextFrame.TextRange.Font.Bold = -1
        $tbTitle.TextFrame.TextRange.Font.Size = 16
        $tbTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbBody = $s9.Shapes.AddTextbox(1, $cLeft + 20, 200, 235, 260)
        $tbBody.TextFrame.WordWrap = -1
        $tbBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $item.Bullets)
        $tbBody.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbBody.TextFrame.TextRange.Font.Size = 11.5
        $tbBody.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # ==========================================
    # SLIDE 10: QUALITY ASSURANCE & METRICS
    # ==========================================
    Write-Host "Creating Slide 10: Quality Assurance..."
    $s10 = Add-HeliosSlide "Quality Assurance: Verification & Metrics" "TESTING & RELIABILITY"
    
    # 4 Stat Counters
    $stats = @(
        @{ Val = "8 / 8"; Label = "UNIT TESTS PASSING"; Sub = "100% Test Success Rate"; Color = $C_GREEN },
        @{ Val = "< 0.4s"; Label = "TEST SUITE DURATION"; Sub = "Ultra-Fast Regression Runs"; Color = $C_PURPLE },
        @{ Val = "~60 FPS"; Label = "UI REFRESH RATE"; Sub = "16ms Timer Dispatch Interval"; Color = $C_MAGENTA },
        @{ Val = "0 KB"; Label = "THIRD-PARTY AI BLOAT"; Sub = "Native Java 17 HttpClient"; Color = $C_AMBER }
    )

    for ($i = 0; $i -lt 4; $i++) {
        $cLeft = 50 + ($i * 218)
        $item = $stats[$i]
        $c = Add-Card $s10 $cLeft 110 206 130 $C_CARD $C_BORDER
        
        $tbVal = $s10.Shapes.AddTextbox(1, $cLeft + 16, 120, 174, 40)
        $tbVal.TextFrame.TextRange.Text = $item.Val
        $tbVal.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbVal.TextFrame.TextRange.Font.Bold = -1
        $tbVal.TextFrame.TextRange.Font.Size = 28
        $tbVal.TextFrame.TextRange.Font.Color.RGB = $item.Color
        
        $tbLabel = $s10.Shapes.AddTextbox(1, $cLeft + 16, 165, 174, 20)
        $tbLabel.TextFrame.TextRange.Text = $item.Label
        $tbLabel.TextFrame.TextRange.Font.Name = "Segoe UI Semibold"
        $tbLabel.TextFrame.TextRange.Font.Size = 9.5
        $tbLabel.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
        
        $tbSub = $s10.Shapes.AddTextbox(1, $cLeft + 16, 185, 174, 40)
        $tbSub.TextFrame.WordWrap = -1
        $tbSub.TextFrame.TextRange.Text = $item.Sub
        $tbSub.TextFrame.TextRange.Font.Name = "Segoe UI"
        $tbSub.TextFrame.TextRange.Font.Size = 10.5
        $tbSub.TextFrame.TextRange.Font.Color.RGB = $C_MUTED
    }

    # Bottom Test Suite Verification Card
    $cardVerify = Add-Card $s10 50 260 860 220 $C_CARD_ALT $C_PURPLE
    $tbVTitle = $s10.Shapes.AddTextbox(1, 75, 275, 810, 30)
    $tbVTitle.TextFrame.TextRange.Text = "Comprehensive Automated Test Suite Coverage (ExpenseTrackerTest.java)"
    $tbVTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbVTitle.TextFrame.TextRange.Font.Bold = -1
    $tbVTitle.TextFrame.TextRange.Font.Size = 15
    $tbVTitle.TextFrame.TextRange.Font.Color.RGB = $C_TEXT
    
    $vCols = @(
        "- Animation Mathematics: Validates exact Ease-Out Cubic curve f(0)=0, f(1)=1, f(0.5)=0.875 and color lerp formulas.`n- Multi-Currency System: Verifies live currency switching across USD, EUR, GBP, INR, and JPY.`n- Category and Transaction DAO: Tests CRUD insertion, auto-generated IDs, search filters, and updates.",
        "- Permanent Persistence: Validates that updated records persist across sessions without SQLite path drift.`n- Natural Language Parser: Verifies extraction of amount, date (yesterday/today), method, and category.`n- Offline Financial Advisor: Verifies statistical audit generation, savings roadmaps, and health scoring."
    )
    
    $tbV1 = $s10.Shapes.AddTextbox(1, 75, 315, 390, 150)
    $tbV1.TextFrame.WordWrap = -1
    $tbV1.TextFrame.TextRange.Text = $vCols[0]
    $tbV1.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbV1.TextFrame.TextRange.Font.Size = 11.5
    $tbV1.TextFrame.TextRange.Font.Color.RGB = $C_MUTED

    $tbV2 = $s10.Shapes.AddTextbox(1, 485, 315, 400, 150)
    $tbV2.TextFrame.WordWrap = -1
    $tbV2.TextFrame.TextRange.Text = $vCols[1]
    $tbV2.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbV2.TextFrame.TextRange.Font.Size = 11.5
    $tbV2.TextFrame.TextRange.Font.Color.RGB = $C_MUTED

    # ==========================================
    # SLIDE 11: CONCLUSION & FUTURE ROADMAP
    # ==========================================
    Write-Host "Creating Slide 11: Conclusion & Roadmap..."
    $s11 = Add-HeliosSlide "Conclusion & Future Roadmap" "SUMMARY & NEXT STEPS"
    
    $cardK = Add-Card $s11 50 110 415 370 $C_CARD $C_BORDER
    $tbKTitle = $s11.Shapes.AddTextbox(1, 75, 130, 365, 30)
    $tbKTitle.TextFrame.TextRange.Text = "Project Accomplishments"
    $tbKTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbKTitle.TextFrame.TextRange.Font.Bold = -1
    $tbKTitle.TextFrame.TextRange.Font.Size = 18
    $tbKTitle.TextFrame.TextRange.Font.Color.RGB = $C_GREEN
    
    $kPoints = @(
        "Modernized Desktop Swing: Proved that Java Swing can match high-end modern SaaS aesthetics with custom Java2D rendering and 60 FPS motion.",
        "Zero-Bloat AI Integration: Successfully deployed Dual-Mode AI (Offline Heuristics + Cloud Gemini) using pure Java 17 standard libraries.",
        "Bulletproof Persistence: Resolved SQLite path resolution to guarantee permanent data storage across any launch method.",
        "Production-Grade Packaging: Delivered one-click silent execution (.vbs), standard batch scripts, and full VS Code developer support."
    )
    $tbKBody = $s11.Shapes.AddTextbox(1, 75, 175, 365, 280)
    $tbKBody.TextFrame.WordWrap = -1
    $tbKBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $kPoints)
    $tbKBody.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbKBody.TextFrame.TextRange.Font.Size = 12
    $tbKBody.TextFrame.TextRange.Font.Color.RGB = $C_TEXT

    $cardR = Add-Card $s11 495 110 415 370 $C_CARD_ALT $C_PURPLE
    $tbRTitle = $s11.Shapes.AddTextbox(1, 520, 130, 365, 30)
    $tbRTitle.TextFrame.TextRange.Text = "Future Roadmap Opportunities"
    $tbRTitle.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbRTitle.TextFrame.TextRange.Font.Bold = -1
    $tbRTitle.TextFrame.TextRange.Font.Size = 18
    $tbRTitle.TextFrame.TextRange.Font.Color.RGB = $C_MAGENTA
    
    $rPoints = @(
        "Recurring Subscriptions Engine: Automatic detection of monthly recurring charges with predictive cashflow warnings.",
        "Bank Statement OCR: Drag-and-drop PDF/CSV bank statement ingestion with AI auto-categorization.",
        "Multi-Wallet & Portfolio Sync: Extend beyond basic expenses to track stocks, crypto portfolios, and real estate assets.",
        "Cross-Platform Native Bundling: Package as native Windows .msi / .exe installers via jpackage for zero-JRE environments."
    )
    $tbRBody = $s11.Shapes.AddTextbox(1, 520, 175, 365, 280)
    $tbRBody.TextFrame.WordWrap = -1
    $tbRBody.TextFrame.TextRange.Text = [string]::Join("`n`n", $rPoints)
    $tbRBody.TextFrame.TextRange.Font.Name = "Segoe UI"
    $tbRBody.TextFrame.TextRange.Font.Size = 12
    $tbRBody.TextFrame.TextRange.Font.Color.RGB = $C_TEXT

    # ==========================================
    # SAVE & CLEANUP
    # ==========================================
    $finalPath = "C:\Users\ABHISHEK\.gemini\antigravity\scratch\expense-tracker\Helios_Expense_Tracker_Presentation.pptx"
    Write-Host "Saving presentation to $finalPath..."
    $pres.SaveAs($finalPath)
    $pres.Close()
    $ppt.Quit()
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($ppt) | Out-Null
    
    Write-Host "SUCCESS: Generated presentation file at $finalPath"
} catch {
    Write-Host "ERROR GENERATING PPT: $($_.Exception.ToString())"
    if ($ppt) {
        try { $ppt.Quit() } catch {}
    }
}
