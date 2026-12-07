/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.inheritancetaxonpensionsstubs.controllers

import play.api.libs.json.Json

import java.time.Instant
import play.api.mvc.{AnyContent, ControllerComponents, Request, Result}
import uk.gov.hmrc.inheritancetaxonpensionsstubs.utils.APIResponses
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendController

import javax.inject.Inject
import scala.concurrent.Future

class IhtpControllerBase @Inject() (cc: ControllerComponents) extends BackendController(cc) with APIResponses {

  private def withCorrelationId(result: Result, request: Request[AnyContent]): Result =
    result.withHeaders(
      "Content-Type" -> "application/json",
      "CorrelationId" -> request.headers.get("correlationId").getOrElse("")
    )

  private def unprocessable(code: String, text: String, request: Request[AnyContent]): Future[Result] =
    Future.successful(
      withCorrelationId(
        UnprocessableEntity(
          Json.obj(
            "errors" -> Json.arr(
              Json.obj(
                "processingDate" -> Instant.now(),
                "code" -> code,
                "text" -> text
              )
            )
          )
        ),
        request
      )
    )

  private def badRequest(code: String, message: String, request: Request[AnyContent]): Future[Result] =
    Future.successful(
      withCorrelationId(
        BadRequest(
          Json.obj(
            "error" -> Json.obj(
              "code" -> code,
              "message" -> message,
              "logID" -> "95842FD81D915A2FA4B525772883DEAF"
            )
          )
        ),
        request
      )
    )

  private def serviceUnavailable(code: String, reason: String, request: Request[AnyContent]): Future[Result] =
    Future.successful(
      withCorrelationId(
        ServiceUnavailable(
          Json.obj(
            "error" -> Json.obj(
              "code" -> code,
              "reason" -> reason
            )
          )
        ),
        request
      )
    )

  private def internalServerError(code: String, message: String, request: Request[AnyContent]): Future[Result] =
    Future.successful(
      withCorrelationId(
        InternalServerError(
          Json.obj(
            "error" -> Json.obj(
              "code" -> code,
              "message" -> message,
              "logID" -> "95842FD81D915A2FA4B525772883DEAF"
            )
          )
        ),
        request
      )
    )

  // 400 - Bad request:
  def invalidSrn400Response(request: Request[AnyContent]): Future[Result] =
    badRequest(
      "INVALID_SRN",
      "Submission has not passed validation. Invalid parameter srn.",
      request
    )

  // 422 - 004: Duplicate submission:
  def duplicateSubmission422Response(request: Request[AnyContent]): Future[Result] =
    unprocessable(
      "004",
      "Duplicate submission acknowledgment reference",
      request
    )

  // 422 - Unprocessable Entity:
  def unprocessable422Response(request: Request[AnyContent]): Future[Result] =
    unprocessable(
      "UNPROCESSABLE_ENTITY",
      "The remote endpoint returned unprocessable",
      request
    )

  // 503 - Service unavailable:
  def serviceUnavailable503Response(request: Request[AnyContent]): Future[Result] =
    serviceUnavailable(
      "SERVICE_UNAVAILABLE",
      "The remote endpoint has indicated that the service is unavailable",
      request
    )

  // 500 - Internal server error:
  def internalServerError500Response(request: Request[AnyContent]): Future[Result] =
    internalServerError(
      "INTERNAL_SERVER_ERROR",
      "Something went wrong.",
      request
    )
}
