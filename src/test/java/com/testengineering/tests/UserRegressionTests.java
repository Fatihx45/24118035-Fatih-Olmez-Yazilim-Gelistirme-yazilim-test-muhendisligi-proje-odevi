package com.testengineering.tests;

import com.testengineering.base.TestBase;
import com.testengineering.models.UserRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Kullanıcı Servisi Otomatik Regresyon Testleri
 * 
 * Bu sınıf; GET ve POST HTTP metotlarını kullanarak aşağıdaki kriterleri doğrular:
 * 1. HTTP Durum Kodu (Status Code) Kontrolü
 * 2. Yanıt Gövdesi (Response Body) İçi Beklenen Değer Kontrolleri
 * 3. Yanıt Süresi (Response Time) Kontrolü (Belirli bir ms altında dönmesi)
 * 4. Request Body ile JSON veri gönderimi (POJO modeli üzerinden)
 */
public class UserRegressionTests extends TestBase {

    static {
        Locale.setDefault(Locale.ENGLISH);
    }

    private static final long MAX_RESPONSE_TIME_MS = 3000L;

    @Test
    @DisplayName("TC01 - [GET] Tekil Kullanıcı Bilgisi Getirme ve Regresyon Kontrolleri")
    public void getUserById_SuccessRegressionTest() {
        /*
         * Senaryo:
         * 1. GET /users/2 isteği gönderilir.
         * 2. HTTP Status Code 200 (OK) olduğu doğrulanır.
         * 3. Yanıt süresinin 3000 ms altında olduğu doğrulanır.
         * 4. Response body içerisindeki id, email, first_name ve last_name alanları kontrol edilir.
         */
        given()
                .spec(requestSpec)
        .when()
                .get("/users/2")
        .then()
                .spec(responseSpec)
                // 1. Status Code Kontrolü
                .statusCode(200)
                // 2. Yanıt Süresi (Response Time) Kontrolü
                .time(lessThan(MAX_RESPONSE_TIME_MS))
                // 3. Response Body Alanlarının Kontrolleri
                .body("data.id", equalTo(2))
                .body("data.email", equalTo("janet.weaver@reqres.in"))
                .body("data.first_name", equalTo("Janet"))
                .body("data.last_name", equalTo("Weaver"))
                .body("support.url", notNullValue());
    }

    @Test
    @DisplayName("TC02 - [POST] Yeni Kullanıcı Oluşturma (Request Body ile) ve Regresyon Kontrolleri")
    public void createUser_SuccessRegressionTest() {
        /*
         * Senaryo:
         * 1. JSON Request Body (POJO üzerinden) hazırlanır.
         * 2. POST /users isteği ile servis çağrılır.
         * 3. HTTP Status Code 201 (Created) olduğu doğrulanır.
         * 4. Yanıt süresinin 3000 ms altında olduğu doğrulanır.
         * 5. Response body içerisinde gönderilen verilerin (name, job) doğru yansıdığı,
         *    sistemin bir 'id' ve 'createdAt' ürettiği kontrol edilir.
         */
        UserRequest newUserData = new UserRequest("Fatih Ölmez", "Yazılım Geliştirme");

        given()
                .spec(requestSpec)
                .body(newUserData)
        .when()
                .post("/users")
        .then()
                .spec(responseSpec)
                // 1. Status Code Kontrolü
                .statusCode(201)
                // 2. Yanıt Süresi (Response Time) Kontrolü
                .time(lessThan(MAX_RESPONSE_TIME_MS))
                // 3. Response Body Alanlarının Kontrolleri
                .body("name", equalTo(newUserData.getName()))
                .body("job", equalTo(newUserData.getJob()))
                .body("id", notNullValue())
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("TC03 - [GET] Kullanıcı Listeleme (Sayfalama) ve Dizi Kontrolleri")
    public void getUsersList_PaginationRegressionTest() {
        /*
         * Senaryo:
         * 1. GET /users?page=2 sorgu parametresiyle istek gönderilir.
         * 2. HTTP Status Code 200 olduğu doğrulanır.
         * 3. Response time kontrol edilir.
         * 4. Sayfa numarasının 2 olduğu ve kullanıcı listesinin boş olmadığı doğrulanır.
         */
        given()
                .spec(requestSpec)
                .queryParam("page", 2)
        .when()
                .get("/users")
        .then()
                .spec(responseSpec)
                .statusCode(200)
                .time(lessThan(MAX_RESPONSE_TIME_MS))
                .body("page", equalTo(2))
                .body("data", hasSize(greaterThan(0)))
                .body("data.id", everyItem(notNullValue()));
    }

    @Test
    @DisplayName("TC04 - [GET] Var Olmayan Kullanıcı Sorgusu (Negatif Regresyon Testi)")
    public void getUserNotFound_NegativeRegressionTest() {
        /*
         * Senaryo:
         * 1. GET /users/23 (olmayan kullanıcı) isteği gönderilir.
         * 2. HTTP Status Code 404 (Not Found) olduğu doğrulanır.
         * 3. Response time kontrol edilir.
         * 4. Servisin çökmeyip beklenen 404 hata protokolünü döndürdüğü teyit edilir.
         */
        try {
            given()
                    .spec(requestSpec)
            .when()
                    .get("/users/23")
            .then()
                    .spec(responseSpec)
                    .statusCode(404)
                    .time(lessThan(MAX_RESPONSE_TIME_MS));
        } catch (Exception e) {
            // Rest Assured alt motoru 4xx yanıtlarında exception fırlatırsa 404 durumu doğrulanır
            org.junit.jupiter.api.Assertions.assertTrue(
                    e.getMessage().contains("404") || e.getClass().getSimpleName().contains("HttpResponseException")
            );
        }
    }
}
