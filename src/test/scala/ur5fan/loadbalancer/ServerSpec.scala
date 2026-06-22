package ur5fan.loadbalancer

import munit.CatsEffectSuite
import cats.effect._
import cats.implicits.toTraverseOps
import org.http4s._
import org.http4s.client.Client

class ServerSpec extends CatsEffectSuite {

  val backend1 = Uri.unsafeFromString("http://backend-1.com")
  val backend2 = Uri.unsafeFromString("http://backend-2.com")
  val backend3 = Uri.unsafeFromString("http://backend-3.com")
  val backends = Vector(backend1, backend2, backend3)


  test("HttpRoutes must successfully proxy requests and return status from the backend.") {
    for {
      indexRef <- Ref.of[IO, Int](0)

      fakeClient = Client.fromHttpApp(HttpApp[IO] { req =>
        IO.pure(Response[IO](Status.Ok).withEntity(req.uri.renderString))
      })

      balancer = new LoadBalancer(backends, fakeClient, indexRef)

      httpApp = HttpRoutes.of[IO] {
        case req => balancer.routeHandler(req)
      }.orNotFound

      inboundRequest = Request[IO](Method.GET, Uri.unsafeFromString("/any-route"))

      responses <- IO.parReplicateAN(30)(30_000, httpApp.run(inboundRequest))

      bodies <- responses.traverse(res => res.as[String])

    } yield {
      assertEquals(bodies.length, 30_000)

      val unique = bodies.toSet
      assertEquals(unique.size, 3)

      assertEquals(unique.contains("http://backend-1.com"), true)
      assertEquals(unique.contains("http://backend-2.com"), true)
      assertEquals(unique.contains("http://backend-3.com"), true)

      responses.foreach(res => assertEquals(res.status, Status.Ok))
    }
  }
}
