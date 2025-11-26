package com.is1102.solidarityhub.views;

import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.AfectadoDTO;
import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.NecesidadDTO;
import com.is1102.solidarityhub.layerbackend.models.ObjetoAfectado;
import com.is1102.solidarityhub.patterns.factory.ObjetoAfectadoFactory;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datepicker.DatePickerVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.*;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.FontIcon;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.select.SelectVariant;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextFieldVariant;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.task.TaskExecutor;
import org.vaadin.addons.componentfactory.spinner.Spinner;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@PageTitle("Afectados")
@Route(value="afectados",layout=MainLayout.class)
public class AfectadosView extends VerticalLayout {

    private final TaskExecutor taskExecutor;

    private List<Long> necesidadesArchivadas;
    private final Grid<AfectadoDTO> grid = new Grid<>(AfectadoDTO.class, false);
    private final List<AfectadoDTO> afectados = new ArrayList<>();
    private List<LocalizacionDTO> localizaciones;
    GridListDataView<AfectadoDTO> dataGrid;
    AffectedFilter affectedFilter;

    public AfectadosView(@Qualifier("taskExecutorSalsisa") TaskExecutor taskExecutor) {
        this.taskExecutor = taskExecutor;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        setMargin(false);

        initAfectadosView();
    }

    private void initAfectadosView(){
        anadirTituloView();
        anadirGrid();
        necesidadesArchivadas = new ArrayList<>();
        dataGrid = grid.setItems(afectados);
        affectedFilter = new AffectedFilter(dataGrid);


        addAttachListener(attachEvent -> {
            UI ui = attachEvent.getUI();
            taskExecutor.execute(() -> ui.access(this::generarColumnasGrid));
            taskExecutor.execute(() -> {
                ui.access(()->grid.setEmptyStateComponent(cargandoDatos()));
                localizaciones = BackendService.getFromBackend(BackendService.BACKEND + "/api/localizaciones", new ParameterizedTypeReference<List<LocalizacionDTO>>() {}).getData();
                necesidadesArchivadas = new ObjetoAfectadoFactory().crearObjeto().obtenerNecesidadesArchivadas();
                afectados.clear();
                afectados.addAll(new ObjetoAfectadoFactory().crearObjeto().obtenerAfectados());
                ui.access(() -> {
                    dataGrid.refreshAll();
                    Notification notification = Notification.show("Datos cargados correctamente");
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    notification.setPosition(Notification.Position.BOTTOM_END);
                    notification.setDuration(2000);
                    grid.setEmptyStateComponent(new Div("No se han encontrado afectados."));
                });
            });
        });
    }

    private void anadirTituloView(){
        DrawerToggle toggle = new DrawerToggle();

        H2 viewTitle = new H2("Afectados");
        viewTitle.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        HorizontalLayout wrapper = new HorizontalLayout(toggle, viewTitle);
        wrapper.setAlignItems(FlexComponent.Alignment.CENTER);
        wrapper.setSpacing(false);
        wrapper.setPadding(false);
        wrapper.setMargin(false);

        add(wrapper);

        Hr hr = new Hr();
        hr.getStyle().set("margin", "0");

        add(hr);
    }

    private void anadirGrid(){
        generarGrid();
        VerticalLayout gridLayout = new VerticalLayout();
        gridLayout.setSizeFull();
        gridLayout.addClassName(LumoUtility.Padding.MEDIUM);
        gridLayout.add(grid);
        gridLayout.setSpacing(false);

        add(gridLayout);
    }

    private void generarGrid(){

        grid.setSizeFull();
        grid.getStyle().set("border-radius", "12px")
                .set("overflow", "hidden");
        grid.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);

        //generarColumnasGrid();
    }

    private void generarColumnasGrid(){
        Grid.Column<AfectadoDTO> activoCol = grid.addComponentColumn(afectado -> createStatusIcon(afectado.getActivo()))
                .setTooltipGenerator(afectado -> afectado.getActivo() ? "Activo" : "Inactivo")
                .setWidth("100px").setTextAlign(ColumnTextAlign.CENTER)
                .setComparator(afectado -> afectado.getActivo() ? 1 : 0);

        Grid.Column<AfectadoDTO> nombreCol = grid.addColumn(AfectadoDTO::getNombre).setWidth("125px");
        Grid.Column<AfectadoDTO> apellidosCol = grid.addColumn(AfectadoDTO::getApellidos).setWidth("160px");
        Grid.Column<AfectadoDTO> fechaCol = grid.addColumn(AfectadoDTO::getFecha).setWidth("180px").setTextAlign(ColumnTextAlign.CENTER);
        Grid.Column<AfectadoDTO> necesidadesCol = generarColumnaNecesidades(grid).setWidth("190px");
        Grid.Column<AfectadoDTO> dniCol = grid.addColumn(AfectadoDTO::getDni).setWidth("130px");
        Grid.Column<AfectadoDTO> emailCol = grid.addColumn(AfectadoDTO::getEmail).setWidth("265px");
        Grid.Column<AfectadoDTO> telefonoCol = grid.addColumn(AfectadoDTO::getTelefono).setWidth("125px");
        Grid.Column<AfectadoDTO> direccionCol = grid.addColumn(AfectadoDTO::getDireccion).setWidth("250px");
        Grid.Column<AfectadoDTO> localizacionCol = grid.addColumn(afectadoDTO -> {
            for (LocalizacionDTO localizacion : localizaciones) {
                if (localizacion.getIdLocalizacion().equals(afectadoDTO.getLocalizacion())) {
                    return localizacion.getLatitud()+", "+localizacion.getLongitud();
                }
            }
            return "No disponible";
        }).setWidth("180px");

        grid.getColumns().forEach(column -> {
            column.setResizable(true);
            column.setFlexGrow(1);
            if(!column.equals(necesidadesCol)) column.setSortable(true);
        });

        grid.getHeaderRows().clear();
        HeaderRow headerRow = grid.appendHeaderRow();

        headerRow.getCell(nombreCol).setComponent(
                generarFiltro("Nombre", affectedFilter::setNombre));

        headerRow.getCell(apellidosCol).setComponent(
                generarFiltro("Apellidos", affectedFilter::setApellidos));

        headerRow.getCell(dniCol).setComponent(
                generarFiltro("DNI", affectedFilter::setDni));

        headerRow.getCell(fechaCol).setComponent(
                generarFiltroFecha(affectedFilter::setFecha));

        headerRow.getCell(emailCol).setComponent(
                generarFiltro("Email", affectedFilter::setEmail));

        headerRow.getCell(telefonoCol).setComponent(
                generarFiltro("Teléfono", affectedFilter::setTelefono));

        headerRow.getCell(direccionCol).setComponent(
                generarFiltro("Dirección", affectedFilter::setDireccion));

        headerRow.getCell(necesidadesCol).setComponent(generarHeaderTexto("Necesidades"));

        headerRow.getCell(localizacionCol).setComponent(generarHeaderTexto("Localización"));

        headerRow.getCell(activoCol).setComponent(
                generarFiltroActivo(affectedFilter::setActivo));

        grid.sort(GridSortOrder.desc(activoCol).build());
    }

    private static Component generarFiltro(String labelText,
                                                Consumer<String> filterChangeConsumer) {

        NativeLabel label = new NativeLabel(labelText);
        label.getStyle().set("padding-top", "0px")
                .set("font-size", "var(--lumo-font-size-xs)");
        TextField textField = new TextField();
        textField.setValueChangeMode(ValueChangeMode.EAGER);
        textField.setClearButtonVisible(true);
        textField.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        textField.setWidthFull();
        textField.getStyle().set("max-width", "100%");
        textField.addValueChangeListener(
                e -> filterChangeConsumer.accept(e.getValue()));
        VerticalLayout layout = new VerticalLayout(label, textField);
        layout.getThemeList().clear();
        layout.getThemeList().add("spacing-xs");

        return layout;
    }

    private static Component generarFiltroFecha(Consumer<LocalDate> filterChangeConsumer) {

        NativeLabel label = new NativeLabel("Fecha registro");
        label.getStyle().set("padding-top", "0px")
                .set("font-size", "var(--lumo-font-size-xs)");

        DatePicker datePicker = new DatePicker();
        DatePicker.DatePickerI18n spI18n = getDatePickerI18n();

        datePicker.setI18n(spI18n);
        //datePicker.setPlaceholder("DD-MM-AAAA");
        datePicker.setClearButtonVisible(true);
        datePicker.addThemeVariants(DatePickerVariant.LUMO_SMALL);
        datePicker.setWidthFull();
        datePicker.getStyle().set("max-width", "100%");
        datePicker.addValueChangeListener(
                e -> filterChangeConsumer.accept(e.getValue()));
        VerticalLayout layout = new VerticalLayout(label, datePicker);
        layout.getThemeList().clear();
        layout.getThemeList().add("spacing-xs");

        return layout;
    }

    private static DatePicker.DatePickerI18n getDatePickerI18n() {
        DatePicker.DatePickerI18n spI18n = new DatePicker.DatePickerI18n();
        spI18n.setMonthNames(List.of("Enero", "Febrero", "Marzo", "Abril",
                "Mayo", "Junio", "Juli", "Agosto", "Septiembre", "Octubre",
                "Noviembre", "Diciembre"));
        spI18n.setWeekdays(List.of("Domingo", "Lunes", "Martes",
                "Miércoles", "Jueves", "Viernes", "Sábado"));
        spI18n.setWeekdaysShort(
                List.of("Do", "Lu", "Ma", "Mi", "Ju", "Vi", "Sá"));
        spI18n.setToday("Hoy");
        spI18n.setCancel("Cancelar");
        spI18n.setFirstDayOfWeek(1);
        spI18n.setDateFormat("yyyy-MM-dd");
        return spI18n;
    }

    private static Component generarFiltroActivo(Consumer<String> filterChangeConsumer) {

        NativeLabel label = new NativeLabel("Estado");
        label.getStyle().set("padding-top", "0px")
                .set("font-size", "var(--lumo-font-size-xs)");
        Select<String> select = new Select<>();
        select.setItems("Cualquiera","Activo", "Inactivo");
        select.addThemeVariants(SelectVariant.LUMO_SMALL);
        select.setWidthFull();
        select.getStyle().set("max-width", "100%");
        select.addValueChangeListener(e -> filterChangeConsumer.accept(e.getValue()));

        VerticalLayout layout = new VerticalLayout(label, select);
        layout.getThemeList().clear();
        layout.getThemeList().add("spacing-xs");

        return layout;
    }

    private static class AffectedFilter {
        private final GridListDataView<AfectadoDTO> dataView;
        private String nombre;
        private String apellidos;
        private Date fecha;
        private String dni;
        private String email;
        private String telefono;
        private String direccion;
        private Boolean activo;

        public AffectedFilter(GridListDataView<AfectadoDTO> dataView) {
            this.dataView = dataView;
            this.dataView.addFilter(this::test);
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
            this.dataView.refreshAll();
        }

        public void setApellidos(String apellidos) {
            this.apellidos = apellidos;
            this.dataView.refreshAll();
        }

        public void setFecha(LocalDate fecha) {
            if (fecha == null)
                this.fecha = null;
            else
                this.fecha = Date.valueOf(fecha);
            this.dataView.refreshAll();
        }

        public void setTelefono(String telefono) {
            this.telefono = telefono;
            this.dataView.refreshAll();
        }

        public void setDireccion(String direccion) {
            this.direccion = direccion;
            this.dataView.refreshAll();
        }

        public void setActivo(String activo) {
            if(activo.equals("Cualquiera"))
                this.activo = null;
            else
                this.activo = activo.equals("Activo");
            this.dataView.refreshAll();
        }

        public void setEmail(String email) {
            this.email = email;
            this.dataView.refreshAll();
        }

        public void setDni(String dni) {
            this.dni = dni;
            this.dataView.refreshAll();
        }

        public boolean test(AfectadoDTO afectado) {
            boolean matchesActivo = activo == null || afectado.getActivo().equals(activo);
            boolean matchesNombre = matches(afectado.getNombre(), nombre);
            boolean matchesApellidos = matches(afectado.getApellidos(), apellidos);
            boolean matchesFecha = fecha == null || afectado.getFecha().toLocalDate().isEqual(fecha.toLocalDate());
            boolean matchesDni = matches(afectado.getDni(), dni);
            boolean matchesEmail = matches(afectado.getEmail(), email);
            boolean matchesTelefono = matches(String.valueOf(afectado.getTelefono()), telefono);
            boolean matchesDireccion = matches(afectado.getDireccion(), direccion);

            return matchesActivo && matchesNombre && matchesApellidos && matchesFecha
                    && matchesDni && matchesEmail && matchesTelefono && matchesDireccion;
        }

        private boolean matches(String value, String searchTerm) {
            return searchTerm == null || searchTerm.isEmpty()
                    || value.toLowerCase().contains(searchTerm.toLowerCase());
        }
    }

    private Icon createStatusIcon(Boolean estado) {
        Icon icon;
        if (estado) {
            icon = VaadinIcon.CHECK.create();
            icon.getElement().getThemeList().add("badge success");
        } else {
            icon = VaadinIcon.CLOSE_SMALL.create();
            icon.getElement().getThemeList().add("badge error");
        }
        icon.getStyle().set("padding", "var(--lumo-space-xs");
        return icon;
    }

    private Grid.Column<AfectadoDTO> generarColumnaNecesidades(Grid<AfectadoDTO> grid){
        return grid.addComponentColumn(afectado -> {
            List<Long> necesidades = afectado.getNecesidades();

            int pendientes = 0;
            Icon icon;
            String color;

            VerticalLayout desplegable = new VerticalLayout();
            desplegable.setSizeFull();

            for (Long necesidad : necesidades) {
                if (!necesidadesArchivadas.contains(necesidad)){
                    pendientes++;
                }
            }

            if (pendientes == 0){
                icon = VaadinIcon.CHECK_CIRCLE.create();
                color = "var(--lumo-success-text-color)";
            }else{
                icon = VaadinIcon.EXCLAMATION_CIRCLE.create();
                color = "var(--lumo-error-text-color)";
            }

            icon.getStyle().set("width", "var(--lumo-icon-size-s)").set("height", "var(--lumo-icon-size-s)");

            HorizontalLayout pendienteTexto = new HorizontalLayout();
            pendienteTexto.add(icon, new Span(pendientes+" pendientes"));
            pendienteTexto.setSpacing("10px");
            pendienteTexto.getStyle().set("color", color);
            pendienteTexto.setAlignItems(Alignment.CENTER);

            if(pendientes!=0){
                FontIcon expand = new FontIcon("fa","fa-up-right-and-down-left-from-center");
                expand.getStyle().set("color", "var(--lumo-error-color-50pct)");
                expand.setSize("0.8rem");
                pendienteTexto.getStyle().set("cursor", "pointer");
                pendienteTexto.addClickListener(event -> {
                    Dialog dialog = new Dialog();
                    dialog.setCloseOnEsc(true);
                    dialog.setCloseOnOutsideClick(true);
                    dialog.setWidth("75%");
                    dialog.setHeight("75%");
                    dialog.setHeaderTitle("Necesidades pendientes del afectado "+afectado.getNombre()+" "+afectado.getApellidos());

                    dialog.add(generarGridNecesidades(afectado));
                    Button cerrarButton = new Button("Cerrar", e -> dialog.close());
                    cerrarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                    dialog.getFooter().add(cerrarButton);

                    dialog.open();
                });
                pendienteTexto.add(expand);
            }

            return pendienteTexto;
        });
    }

    private Grid<NecesidadDTO> generarGridNecesidades(AfectadoDTO afectado) {
        Grid<NecesidadDTO> gridNecesidades = new Grid<>(NecesidadDTO.class, false);
        gridNecesidades.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);
        gridNecesidades.setSizeFull();
        gridNecesidades.addColumn(NecesidadDTO::getNombre).setHeader("Nombre").setFlexGrow(1).setWidth("35%");
        gridNecesidades.addColumn(NecesidadDTO::getDescripcion).setHeader("Descripción").setFlexGrow(1).setWidth("35%");
        gridNecesidades.addColumn(NecesidadDTO::getUrgencia).setHeader("Urgencia").setFlexGrow(1).setWidth("12%");
        gridNecesidades.addColumn(NecesidadDTO::getFechaCreacion).setHeader("Fecha creación").setFlexGrow(1).setWidth("25%");
        gridNecesidades.getStyle().set("border-radius", "12px");
        gridNecesidades.getStyle().set("overflow", "hidden");

        gridNecesidades.getColumns().forEach(column -> column.setResizable(true));

        ObjetoAfectado objetoAfectado = new ObjetoAfectado();
        List<NecesidadDTO> necesidadesAfectado = objetoAfectado.obtenerNecesidades(afectado.getIdAfectado());
        List<NecesidadDTO> necesidadesNoArchivadas = new ArrayList<>();
        for (NecesidadDTO necesidad : necesidadesAfectado) {
            if (!necesidadesArchivadas.contains(necesidad.getIdNecesidad())) {
                necesidadesNoArchivadas.add(necesidad);
            }
        }
        gridNecesidades.setItems(necesidadesNoArchivadas);
        return gridNecesidades;
    }

    private VerticalLayout generarHeaderTexto(String texto){
        VerticalLayout layout = new VerticalLayout();
        layout.add(new Text(texto));
        layout.getStyle().set("padding-left","0px");
        return layout;
    }

    private Component cargandoDatos() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setJustifyContentMode(JustifyContentMode.CENTER);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setMargin(false);
        layout.setSpacing(true);
        layout.setPadding(false);
        layout.setSizeFull();

        Span cargando = new Span("Cargando datos...");
        cargando.getStyle().set("font-size", "20px");

        Spinner spinner = new Spinner();
        spinner.setSize("20px");
        spinner.setLoading(true);

        layout.add(cargando, spinner);

        return layout;
    }
}

