package ur5fan.loadbalancer

import org.http4s._
import org.http4s.client.Client
import cats.effect.{Ref, IO}

class LoadBalancer(backends: Vector[Uri], client: Client[IO], indexRef: Ref[IO, Int]) {
  def routeHandler(req: Request[IO]): IO[Response[IO]] = {
    for {
      index <- indexRef.modify { idx =>
        val nextIdx = (idx + 1) % backends.length
        (nextIdx, idx)
      }
      targetUri = backends(index)

      proxiedRequest = req.withUri(targetUri)
      _ <- IO.println(s"-> Route request to the : $targetUri")

      response <- client.toHttpApp.run(proxiedRequest)
    } yield response
  }
}
