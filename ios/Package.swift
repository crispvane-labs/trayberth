// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "TrayberthCore",
    platforms: [
        .iOS(.v17),
        .macOS(.v14)
    ],
    products: [
        .library(name: "TrayberthCore", targets: ["TrayberthCore"])
    ],
    targets: [
        .target(
            name: "TrayberthCore",
            path: "Trayberth",
            exclude: [
                "Info.plist",
                "PrivacyInfo.xcprivacy",
                "Assets.xcassets",
                "TrayberthApp.swift",
                "UI/FloorPlanView.swift",
                "UI/Theme/TrayberthTheme.swift",
                "UI/Components/FoodCourtSquareView.swift",
                "UI/Components/AvailabilityLegendView.swift",
                "UI/Components/SettingsSheetView.swift",
                "UI/Components/HelpSheetView.swift"
            ],
            sources: [
                "Data/LocalPreferencesStore.swift",
                "Domain/HelpCatalog.swift",
                "Domain/OrganicGelEngine.swift",
                "UI/TrayberthViewModel.swift"
            ]
        ),
        .testTarget(
            name: "TrayberthTests",
            dependencies: ["TrayberthCore"],
            path: "TrayberthTests"
        )
    ]
)
