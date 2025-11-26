package com.is1102.solidarityhub.layerbackend.backend;

import com.is1102.solidarityhub.layerbackend.dtos.CoordinatesDTO;
import com.is1102.solidarityhub.layerbackend.dtos.RutaDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Service
public class BackendService {

    public static final String BACKEND = "http://localhost:8081";
    public static final String USERNAME = "admin"; //en main es "admin" y en WebVisualizacion "user"
    public static final String PASSWORD = "ClaseDDS";

    public static <T> BackendObject<T> getFromBackend(String url, ParameterizedTypeReference<T> expected) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

            // Crear encabezados con autenticación básica
            HttpHeaders headers = new HttpHeaders();
            String auth = USERNAME + ":" + PASSWORD;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);  // Agregar el encabezado de autorización

            // Imprimir encabezados para depuración
            System.out.println("Solicitud GET: " + headers + "." +url);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<T> respuesta = restTemplate.exchange(url, HttpMethod.GET, entity, expected);

            return generateObject(respuesta);
        } catch (Exception e) {
            e.printStackTrace();  // Esto imprimirá la traza de la excepción
            return new BackendObject<T>(null, HttpStatus.SERVICE_UNAVAILABLE, null);
        }
    }

    public static <T> BackendObject<T> getFromBackend(String url, Class<T> expected) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

            // Crear encabezados con autenticación básica
            HttpHeaders headers = new HttpHeaders();
            String auth = USERNAME + ":" + PASSWORD;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);  // Agregar el encabezado de autorización

            // Imprimir encabezados para depuración
            System.out.println("Solicitud GET: " + headers + "." +url);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<T> respuesta = restTemplate.exchange(url, HttpMethod.GET, entity, expected);

            return generateObject(respuesta);
        } catch (Exception e) {
            e.printStackTrace();  // Esto imprimirá la traza de la excepción
            return new BackendObject<T>(null, HttpStatus.SERVICE_UNAVAILABLE, null);
        }
    }

    public static <T> BackendObject<T> postToBackend(String url, T object, Class<T> expected) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

            // Crear los encabezados para autenticación básica
            HttpHeaders headers = new HttpHeaders();
            String auth = USERNAME + ":" + PASSWORD;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);  // Agregar el encabezado de autorización

            // Establecer el Content-Type para JSON
            headers.setContentType(MediaType.APPLICATION_JSON);

            System.out.println("Solicitud POST: " + headers + "." +url);

            // Crear la entidad con el cuerpo y los encabezados
            HttpEntity<T> entity = new HttpEntity<>(object, headers);

            // Realizar la solicitud POST
            ResponseEntity<T> respuesta = restTemplate.exchange(url, HttpMethod.POST, entity, expected);

            return generateObject(respuesta);
        } catch (Exception e) {
            e.printStackTrace();  // Esto ayudará a identificar cualquier error específico
            return new BackendObject<T>(null, HttpStatus.SERVICE_UNAVAILABLE, null);
        }
    }




    public static <T> HttpStatusCode putToBackend(String url, T object) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<T> entidad = new HttpEntity<>(object, headers);

            ResponseEntity<Void> respuesta = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    entidad,
                    Void.class
            );

            return respuesta.getStatusCode();
        }
        catch (Exception e) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    public static HttpStatusCode deleteFromBackend(String url) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
            String authStr = USERNAME + ":" + PASSWORD;
            String base64Creds = Base64.getEncoder().encodeToString(authStr.getBytes(StandardCharsets.UTF_8));
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + base64Creds);

            HttpEntity<String> entity = new HttpEntity<>(null, headers);

            ResponseEntity<String> respuesta = restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    entity,
                    String.class
            );
            System.out.println(respuesta.getBody().toString());
            System.out.println(respuesta.getStatusCode());
            return respuesta.getStatusCode();
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    public static <T> BackendObject<List<T>> getListFromBackend(String url, ParameterizedTypeReference<List<T>> typeRef) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<List<T>> response = restTemplate.exchange(url, HttpMethod.GET, entity, typeRef);

            return generateObject(response);
        }
        catch (Exception e) {
            return new BackendObject<>(null, HttpStatus.SERVICE_UNAVAILABLE, null);
        }
    }

    private static <T> BackendObject<T> generateObject(ResponseEntity<T> respuesta) {
        HttpStatusCode statusCode = respuesta.getStatusCode();
        HttpHeaders headers = respuesta.getHeaders();
        T cuerpo = respuesta.getBody();
        return new BackendObject<>(headers, statusCode, cuerpo);
    }

    public static <T> BackendObject<T> getFromOpenRouteService(String url, Class<T> expected) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

            HttpHeaders headers = new HttpHeaders();
            String auth = "Accept" +  "application/json, application/geo+json, application/gpx+xml, img/png; charset=utf-8";
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);  // Agregar el encabezado de autorización
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<T> respuesta = restTemplate.exchange(url, HttpMethod.GET, entity, expected);
            return generateObject(respuesta);
        } catch (Exception e) {
            e.printStackTrace();  // Imprime la traza de la excepción
            return new BackendObject<T>(null, HttpStatus.SERVICE_UNAVAILABLE, null);
        }
    }

    public static <T> BackendObject<T> postDirectionsOpenRouteService(String url, CoordinatesDTO coordinates, Class<T> expected) throws RestClientException {
        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

            HttpHeaders headers = new HttpHeaders();
            String auth = "Accept" +  "application/json, application/geo+json, application/gpx+xml, img/png; charset=utf-8";
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);  // Agregar el encabezado de autorización
            HttpEntity<CoordinatesDTO> entity = new HttpEntity<>(coordinates,headers);
            ResponseEntity<T> respuesta = restTemplate.exchange(url, HttpMethod.POST, entity, expected);
            return generateObject(respuesta);
        } catch (Exception e) {
            e.printStackTrace();  // Imprime la traza de la excepción
            return new BackendObject<T>(null, HttpStatus.SERVICE_UNAVAILABLE, null);
        }
    }

}
