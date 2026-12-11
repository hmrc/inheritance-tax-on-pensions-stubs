import sbt.*

object AppDependencies {

  private val bootstrapVersion = "10.9.0"
  val jjwtVersion = "0.13.0"

  val compile = Seq(
    "uk.gov.hmrc"             %% "bootstrap-backend-play-30"  % bootstrapVersion,
    "io.jsonwebtoken" % "jjwt-impl" % jjwtVersion
  )

  val test = Seq(
    "uk.gov.hmrc"             %% "bootstrap-test-play-30"     % bootstrapVersion            % Test,
    "org.scalacheck"          %% "scalacheck"                 % "1.18.1"                    % Test,
    "io.jsonwebtoken" % "jjwt-impl" % jjwtVersion
  )

  val it = Seq.empty
}
