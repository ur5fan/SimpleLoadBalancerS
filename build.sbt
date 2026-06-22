scalaVersion := "2.13.18"

val Http4sVersion = "0.23.34"
val Fs2Version = "3.13.0"
val CatsEffectTestVersion = "1.0.7"

lazy val root = rootProject
  .settings(
    name := "SimpleLoadBalancerS",
    libraryDependencies ++= Seq(
      "co.fs2" %% "fs2-core" % Fs2Version,
      "org.http4s" %% "http4s-core" % Http4sVersion,
      "org.http4s" %% "http4s-dsl" % Http4sVersion,
      "org.http4s" %% "http4s-ember-server" % Http4sVersion,
      "org.http4s" %% "http4s-ember-client" % Http4sVersion,
      "org.typelevel" %% "munit-cats-effect-3" % CatsEffectTestVersion % Test
    )
  )
