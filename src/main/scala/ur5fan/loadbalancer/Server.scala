package ur5fan.loadbalancer

import cats.effect.{IOApp, Ref, Resource, IO}
import com.comcast.ip4s.IpLiteralSyntax
import org.http4s.{HttpRoutes, Uri}
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.implicits._
import org.http4s.server.middleware.Logger

object Server extends IOApp.Simple{

  //Load a list of servers from any places.
  //Current implementation just for simplicity
  val backends: Vector[Uri] = Vector(
    Uri.unsafeFromString("http://localhost:8081"),
    Uri.unsafeFromString("http://localhost:8082"),
    Uri.unsafeFromString("http://localhost:8083"),
    Uri.unsafeFromString("http://localhost:8084")
  )

  override def run: IO[Unit] = {
    val resources = for {
      client <- EmberClientBuilder.default[IO].build
      // Init Ref with 0 for Round-Robin
      indexRef <- Resource.eval(Ref.of[IO, Int](0))
    } yield (client, indexRef)

    resources.use { case (client, indexRef) =>
      val balancer = new LoadBalancer(backends, client, indexRef)

      val routes = HttpRoutes.of[IO] {
        case req => balancer.routeHandler(req)
      }.orNotFound

      val logger = Logger.httpApp(logHeaders = false, logBody = false)(routes)

      IO.println("LoadBalancer start http://localhost:8080 ->...") *>
        EmberServerBuilder.default[IO]
          .withHost(host"0.0.0.0")
          .withPort(port"8080")
          .withHttpApp(logger)
          .build
          .useForever
    }
  }
}
