def gsonVersion: String = "2.13.1"
lazy val gson = "com.google.code.gson" % "gson" % gsonVersion
ThisBuild / version := gsonVersion
ThisBuild / assemblyShadeRules := Seq(
  ShadeRule.rename("com.google.**" -> "org.scalasbt.shadedgson.com.google.@1").inAll
)
ThisBuild / assemblyMergeStrategy := {
  case PathList("META-INF", "versions", xs @ _*) =>
    MergeStrategy.discard
  case x =>
    val oldStrategy = (ThisBuild / assemblyMergeStrategy).value
    oldStrategy(x)
}

lazy val root = (project in file("."))
  .aggregate(shadedGson0, shadedGson)
  .settings(
    publish / skip := true,
  )

lazy val shadedGson0 = (project in file("shaded-gson0"))
  .enablePlugins(AssemblyPlugin)
  .settings(
    name := "gson0",
    autoScalaLibrary := false,
    crossPaths := false,
    libraryDependencies += gson,
    publish / skip := true,
  )

lazy val shadedGson = (project in file("shaded-gson"))
  .settings(
    name := "shaded-gson",
    autoScalaLibrary := false,
    crossPaths := false,
    Compile / packageBin := (shadedGson0 / assembly).value,
  )

ThisBuild / organization := "org.scala-sbt.gson"
ThisBuild / organizationName := "sbt"
ThisBuild / organizationHomepage := Some(url("http://scala-sbt.org/"))
ThisBuild / homepage := scmInfo.value.map(_.browseUrl)
ThisBuild / scmInfo := Some(
  ScmInfo(url("https://github.com/sbt/shaded-gson"), "git@github.com:sbt/shaded-gson.git")
)
ThisBuild / Compile / doc / javacOptions := Nil
ThisBuild / developers := List(
  Developer("eed3si9n", "Eugene Yokota", "@eed3si9n", url("https://github.com/eed3si9n"))
)
ThisBuild / description := "shaded gson"
ThisBuild / licenses := Seq(License.Apache2)
ThisBuild / publishTo := {
  val centralSnapshots = "https://central.sonatype.com/repository/maven-snapshots/"
  val v = (ThisBuild / version).value
  if (v.endsWith("SNAPSHOT")) Some("central-snapshots" at centralSnapshots)
  else localStaging.value
}
