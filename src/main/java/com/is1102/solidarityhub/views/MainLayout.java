package com.is1102.solidarityhub.views;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.FontIcon;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.List;

@Layout
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addDrawerContent();

    }

    private void addDrawerContent() {

        addToDrawer(createHeader(), createNavMain(), createNavData(), createEmptyVerticalLayout());

    }

    private Header createHeader(){

        Span appName = new Span("Solidarity Hub");
        appName.getStyle().set("color","white");
        appName.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.XLARGE);
        Header header = new Header(appName);
        header.addClassNames(LumoUtility.Padding.LARGE);

        return header;
    }

    private SideNav createNavMain() {

        SideNav navMain = new SideNav();

        SideNavItem dashboardItem = new SideNavItem("Dashboard", "dashboard", new FontIcon("fa","fa-chart-simple"));
        SideNavItem mapItem = new SideNavItem("Mapa", "mapa", new FontIcon("fa","fa-map-location-dot"));
        SideNavItem routeItem = new SideNavItem("Rutas", "rutas", new FontIcon("fa","fa-route"));

        navMain.addItem(dashboardItem,mapItem,routeItem);
        navMain.addClassNames(LumoUtility.Padding.Left.LARGE, LumoUtility.Padding.Right.LARGE, LumoUtility.Padding.Bottom.LARGE);

        navMain.getElement().executeJs(
                "const styles = getComputedStyle(this); console.log('Estilos:', styles);"
        );

        return navMain;
    }

    private SideNav createNavData() {
        SideNav navData = new SideNav();

        navData.setLabel("Datos");
        SideNavItem afectadosItem = new SideNavItem("Afectados", "afectados", new FontIcon("fa","fa-triangle-exclamation"));
        SideNavItem voluntariosItem = new SideNavItem("Voluntarios", "voluntarios", new FontIcon("fa","fa-people-group"));
        SideNavItem necesidadesItem = new SideNavItem("Necesidades", "necesidades", new FontIcon("fa","fa-hand-holding-hand"));
        SideNavItem tareasItem = new SideNavItem("Tareas", "tareas", new FontIcon("fa","fa-bars-progress"));
        navData.addItem(afectadosItem,voluntariosItem,necesidadesItem,tareasItem);
        navData.addClassNames(LumoUtility.Padding.Left.LARGE, LumoUtility.Padding.Right.LARGE);

        return navData;
    }

    private VerticalLayout createEmptyVerticalLayout(){
        VerticalLayout layout = new VerticalLayout();
        layout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        layout.setSizeFull();

        layout.addClassNames(LumoUtility.Padding.Bottom.LARGE);

        /*Button toggleButton = new Button("Contraer menú",new Icon(VaadinIcon.ANGLE_LEFT));
        toggleButton.addClickListener(e -> {
            boolean currentlyOpen = isDrawerOpened();
            setDrawerOpened(!currentlyOpen);
            Icon icon = (Icon) toggleButton.getIcon();
            icon.setIcon(String.valueOf(currentlyOpen ? VaadinIcon.ANGLE_RIGHT.create() : VaadinIcon.ANGLE_LEFT.create()));

        });
        toggleButton.setWidth("100%");
        layout.add(toggleButton);*/

        return layout;
    }
}