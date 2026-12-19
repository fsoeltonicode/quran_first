import com.github.jk1.license.filter.DependencyFilter
import com.github.jk1.license.filter.SpdxLicenseBundleNormalizer
import com.github.jk1.license.render.CsvReportRenderer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.ReportRenderer

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.cyclonedxBom)
    alias(libs.plugins.dependencyLicenseReport)
}

licenseReport {
    // Audit the app's release runtime and the test runtimes used by CI.
    projects = arrayOf(project(":app"))
    configurations = arrayOf(
        "releaseRuntimeClasspath",
        "debugUnitTestRuntimeClasspath",
        "debugAndroidTestRuntimeClasspath"
    )
    outputDir = layout.buildDirectory.dir("reports/dependency-license").get().asFile.absolutePath
    renderers = arrayOf<ReportRenderer>(
        CsvReportRenderer(),
        InventoryHtmlReportRenderer("index.html", "Quran First dependency license inventory")
    )
    filters = arrayOf<DependencyFilter>(SpdxLicenseBundleNormalizer())
}
