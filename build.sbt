ThisBuild / scalaVersion := "3.3.6"

lazy val root = (project in file("."))
  .settings(
    name := "fragsize",
    version := "1.0",
    Compile / mainClass := Some("Main.BamAnalyze"),
    assembly / mainClass := Some("Main.BamAnalyze"),
    assembly / assemblyJarName := "fragsize.jar"
  )

libraryDependencies += "com.github.samtools" % "htsjdk" % "3.0.2"
libraryDependencies += "org.json4s" %% "json4s-native" % "4.0.7"

