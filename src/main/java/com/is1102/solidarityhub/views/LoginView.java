package com.is1102.solidarityhub.views;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.GestorLoginDTO;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.login.LoginOverlay;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

@PageTitle("Iniciar Sesión")
@Route(value="")
@RouteAlias(value="login")
public class LoginView extends Div {

    public LoginView() {
        LoginI18n i18n = LoginI18n.createDefault();

        LoginI18n.Header header = new LoginI18n.Header();
        header.setTitle("Solidarity Hub");
        header.setDescription("Gestión de emergencias");
        i18n.setHeader(header);

        LoginI18n.Form login = i18n.getForm();
        login.setTitle("Iniciar Sesión");
        login.setUsername("Usuario");
        login.setPassword("Contraseña");
        login.setSubmit("Iniciar Sesión");
        login.setForgotPassword("Contactar");
        i18n.setForm(login);

        LoginI18n.ErrorMessage i18nErrorMessage = i18n.getErrorMessage();
        i18nErrorMessage.setTitle("Nombre de usuario o contraseña incorrecto");
        i18nErrorMessage.setMessage("Comprueba que el nombre de usuario y la contraseña son correctos y vuelve a intentarlo");
        i18n.setErrorMessage(i18nErrorMessage);

        LoginOverlay loginOverlay = new LoginOverlay();
        loginOverlay.setI18n(i18n);
        loginOverlay.addLoginListener(loginEvent -> {
            boolean inicioCorrecto = iniciarSesion(loginEvent.getUsername(), loginEvent.getPassword());
            if(inicioCorrecto){
                VaadinSession.getCurrent().setAttribute("usuario", loginEvent.getUsername());
                VaadinSession.getCurrent().setAttribute("contrasena", loginEvent.getPassword());
                UI.getCurrent().navigate("dashboard");
            } else {
                loginOverlay.setError(true);
            }
        });
        add(loginOverlay);

        loginOverlay.setOpened(true);

        loginOverlay.getElement().setAttribute("no-autofocus", "");
    }

    protected boolean iniciarSesion(String usuario, String contra) {
        GestorLoginDTO loginDTO = new GestorLoginDTO();
        loginDTO.setUsuario(usuario);
        loginDTO.setContrasena(contra);
        try{
            BackendObject<GestorLoginDTO> res = BackendService.postToBackend(BackendService.BACKEND + "/api/gestores/login", loginDTO, GestorLoginDTO.class);
            System.out.println(res.getStatusCode());
            if (res.getStatusCode() == HttpStatus.OK){
                System.out.println("Login correcto :)");
                return true;
            }
        } catch (Exception e) {
            System.out.println("Login fallido");
            return false;
        }
        return false;
    }
}
