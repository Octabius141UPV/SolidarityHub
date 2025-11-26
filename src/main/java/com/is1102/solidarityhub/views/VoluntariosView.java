package com.is1102.solidarityhub.views;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.*;
import com.is1102.solidarityhub.views.DashboardView;
import com.is1102.solidarityhub.layerbackend.models.ObjetoAfectado;
import com.is1102.solidarityhub.layerbackend.backend.Pagina;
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


public class VoluntariosView extends VerticalLayout {

    private final TaskExecutor taskExecutor;

    //private List<Long> necesidadesArchivadas;
    private List<HabilidadDTO> habilidades;
    private List<CategoriaDTO> categorias;
    private final Grid<VoluntarioDTO> grid = new Grid<>(VoluntarioDTO.class, false);
    private final List<VoluntarioDTO> voluntarios = new ArrayList<>();

    GridListDataView<VoluntarioDTO> dataGrid;
    VolunteerFilter volunteerFilter;

    public VoluntariosView(@Qualifier("taskExecutorSalsisa") TaskExecutor taskExecutor) {
        this.taskExecutor = taskExecutor;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        setMargin(false);

        initVoluntariosView();
    }

    private void initVoluntariosView(){
        anadirTituloView();
        anadirGrid();
        dataGrid = grid.setItems(voluntarios);
        volunteerFilter = new VolunteerFilter(dataGrid);
        habilidades = new ArrayList<>();
        categorias = new ArrayList<>();

        addAttachListener(attachEvent -> {
            UI ui = attachEvent.getUI();
            taskExecutor.execute(() -> ui.access(this::generarColumnasGrid));
            taskExecutor.execute(() -> {
                ui.access(()->grid.setEmptyStateComponent(cargandoDatos()));
                habilidades = BackendService.getFromBackend(BackendService.BACKEND+"/api/habilidades", new ParameterizedTypeReference<List<HabilidadDTO>>() {}).getData();
                categorias = BackendService.getFromBackend(BackendService.BACKEND+"/api/categorias/ligeras", new ParameterizedTypeReference<List<CategoriaDTO>>() {}).getData();
                voluntarios.clear();
                BackendObject<Pagina<VoluntarioDTO>> paginaVoluntarios = BackendService.getFromBackend(BackendService.BACKEND+"/api/voluntarios/pagina/0/50", new ParameterizedTypeReference<>(){});
                voluntarios.addAll(paginaVoluntarios.getData().getContent());
                ui.access(()->{
                    dataGrid.refreshAll();
                });
                for(int i = 1; i < paginaVoluntarios.getData().getTotalPages()+1; i++){
                    BackendObject<Pagina<VoluntarioDTO>> voluntarioP = BackendService.getFromBackend(BackendService.BACKEND+"/api/voluntarios/pagina/"+i+"/50", new ParameterizedTypeReference<>(){});
                    voluntarios.addAll(voluntarioP.getData().getContent());
                    ui.access(()->{
                        dataGrid.refreshAll();
                    });
                }
                ui.access(() -> {
                    Notification notification = Notification.show("Datos cargados correctamente");
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    notification.setPosition(Notification.Position.BOTTOM_END);
                    notification.setDuration(2000);
                    grid.setEmptyStateComponent(new Div("No se han encontrado voluntarios."));
                });
            });
        });
    }

    private void anadirTituloView(){
        DrawerToggle toggle = new DrawerToggle();

        H2 viewTitle = new H2("Voluntarios");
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
        Grid.Column<VoluntarioDTO> activoCol = grid.addComponentColumn(voluntario -> createStatusIcon(voluntario.getActivo()))
                .setTooltipGenerator(voluntario -> {
                        if(voluntario.getActivo()==null) return "No disponible";
                        else if(voluntario.getActivo()) return "Activo";
                        else return "Inactivo";
                })
                .setWidth("100px").setTextAlign(ColumnTextAlign.CENTER)
                .setComparator(voluntario -> {
                    if (voluntario.getActivo()==null) return -1;
                    if (voluntario.getActivo()) return 1;
                    else return 0;
                });
        Grid.Column<VoluntarioDTO> nombreCol = grid.addColumn(VoluntarioDTO::getNombre).setWidth("125px");
        Grid.Column<VoluntarioDTO> apellidosCol = grid.addColumn(VoluntarioDTO::getApellidos).setWidth("160px");
        Grid.Column<VoluntarioDTO> fechaCol = grid.addColumn(VoluntarioDTO::getFecha).setWidth("180px").setTextAlign(ColumnTextAlign.CENTER);
        Grid.Column<VoluntarioDTO> habilidadesCol = generarColumnaList("habilidades").setWidth("190px");
        Grid.Column<VoluntarioDTO> categoriasCol = generarColumnaList("categorías").setWidth("180px");
        Grid.Column<VoluntarioDTO> tareasCol = generarColumnaList("tareas").setWidth("160px");
        Grid.Column<VoluntarioDTO> dniCol = grid.addColumn(VoluntarioDTO::getDni).setWidth("130px");
        Grid.Column<VoluntarioDTO> emailCol = grid.addColumn(VoluntarioDTO::getEmail).setWidth("265px");
        Grid.Column<VoluntarioDTO> telefonoCol = grid.addColumn(VoluntarioDTO::getTelefono).setWidth("125px");
        Grid.Column<VoluntarioDTO> direccionCol = grid.addColumn(VoluntarioDTO::getDireccion).setWidth("250px");
        //Grid.Column<VoluntarioDTO> localizacionCol = grid.addColumn(afectado -> localizaciones.get(afectado.getIdAfectado())).setWidth("160px");

        grid.getColumns().forEach(column -> {
            column.setResizable(true);
            column.setFlexGrow(1);
            //if(!column.equals(necesidadesCol))
                column.setSortable(true);
        });

        grid.getHeaderRows().clear();
        HeaderRow headerRow = grid.appendHeaderRow();

        headerRow.getCell(nombreCol).setComponent(
                generarFiltro("Nombre", volunteerFilter::setNombre));

        headerRow.getCell(apellidosCol).setComponent(
                generarFiltro("Apellidos", volunteerFilter::setApellidos));

        headerRow.getCell(dniCol).setComponent(
                generarFiltro("DNI", volunteerFilter::setDni));

        headerRow.getCell(fechaCol).setComponent(
                generarFiltroFecha(volunteerFilter::setFecha));

        headerRow.getCell(emailCol).setComponent(
                generarFiltro("Email", volunteerFilter::setEmail));

        headerRow.getCell(telefonoCol).setComponent(
                generarFiltro("Teléfono", volunteerFilter::setTelefono));

        headerRow.getCell(direccionCol).setComponent(
                generarFiltro("Dirección", volunteerFilter::setDireccion));

        headerRow.getCell(habilidadesCol).setComponent(generarHeaderTexto("Habilidades"));
        headerRow.getCell(categoriasCol).setComponent(generarHeaderTexto("Categorías"));
        headerRow.getCell(tareasCol).setComponent(generarHeaderTexto("Tareas"));

        //headerRow.getCell(localizacionCol).setComponent(generarHeaderTexto("Localización"));

        headerRow.getCell(activoCol).setComponent(
                generarFiltroActivo(volunteerFilter::setActivo));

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

    private static class VolunteerFilter {
        private final GridListDataView<VoluntarioDTO> dataView;
        private String nombre;
        private String apellidos;
        private Date fecha;
        private String dni;
        private String email;
        private String telefono;
        private String direccion;
        private Boolean activo;

        public VolunteerFilter(GridListDataView<VoluntarioDTO> dataView) {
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

        public boolean test(VoluntarioDTO afectado) {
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
        if(estado==null) {
            icon = VaadinIcon.QUESTION.create();
            icon.getElement().getThemeList().add("badge contrast");
        }else if (estado) {
            icon = VaadinIcon.CHECK.create();
            icon.getElement().getThemeList().add("badge success");
        } else {
            icon = VaadinIcon.CLOSE_SMALL.create();
            icon.getElement().getThemeList().add("badge error");
        }
        icon.getStyle().set("padding", "var(--lumo-space-xs");
        return icon;
    }

    private Grid.Column<VoluntarioDTO> generarColumnaList(String textoPlural){
        return grid.addComponentColumn(voluntario -> {
            int contador;
            int id;
            if (textoPlural.equalsIgnoreCase("habilidades")) {
                contador = voluntario.getIdHabilidades().size();
                id = 1;
            } else if (textoPlural.equalsIgnoreCase("categorías")){
                contador = voluntario.getIdCategorias().size();
                id = 2;
            }else if(textoPlural.equalsIgnoreCase("tareas")){
                contador = voluntario.getIdTareas().size();
                id = 3;
            }else {
                id = 0;
                contador = 0;
            }
            Icon icon;
            String color;

            VerticalLayout desplegable = new VerticalLayout();
            desplegable.setSizeFull();

            if (contador != 0){
                icon = VaadinIcon.CHECK_CIRCLE.create();
                color = "hsl(214, 90%, 48%)";
            }else{
                icon = VaadinIcon.QUESTION_CIRCLE.create();
                color = "hsla(214, 82.5%, 90%, 0.595)";
            }

            icon.getStyle().set("width", "var(--lumo-icon-size-s)").set("height", "var(--lumo-icon-size-s)");

            HorizontalLayout columnaListTexto = new HorizontalLayout();
            columnaListTexto.add(icon, new Span(contador+" "+textoPlural));
            columnaListTexto.setSpacing("10px");
            columnaListTexto.getStyle().set("color", color);
            columnaListTexto.setAlignItems(Alignment.CENTER);

            if(contador!=0){
                FontIcon expand = new FontIcon("fa","fa-up-right-and-down-left-from-center");
                expand.getStyle().set("color", "var(--lumo-primary-color-50pct)");
                columnaListTexto.getStyle().set("cursor", "pointer");
                expand.setSize("0.8rem");
                columnaListTexto.addClickListener(event -> {
                    Dialog dialog = new Dialog();
                    dialog.setCloseOnEsc(true);
                    dialog.setCloseOnOutsideClick(true);
                    dialog.setWidth("75%");
                    dialog.setHeight("75%");
                    String tituloDialogo = textoPlural.substring(0, 1).toUpperCase() + textoPlural.substring(1).toLowerCase();
                    dialog.setHeaderTitle(tituloDialogo + " del voluntario " + voluntario.getNombre()+" "+voluntario.getApellidos());

                    if(id==1)
                        dialog.add(generarGridHabilidades(voluntario));
                    else if(id==2)
                        dialog.add(generarGridCategorias(voluntario));
                    else if(id==3)
                        dialog.add(generarGridTareas(voluntario));
                    Button cerrarButton = new Button("Cerrar", e -> dialog.close());
                    cerrarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                    dialog.getFooter().add(cerrarButton);

                    dialog.open();
                });
                columnaListTexto.add(expand);
            }

            return columnaListTexto;
        });
    }

    private Grid<HabilidadDTO> generarGridHabilidades(VoluntarioDTO voluntario) {
        Grid<HabilidadDTO> gridHabilidades = new Grid<>(HabilidadDTO.class, false);
        gridHabilidades.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);
        gridHabilidades.setSizeFull();
        gridHabilidades.addColumn(HabilidadDTO::getNombre).setHeader("Nombre").setFlexGrow(1).setWidth("30%");
        gridHabilidades.addColumn(HabilidadDTO::getDescripcion).setHeader("Descripción").setFlexGrow(1).setWidth("55%");
        gridHabilidades.addColumn(habilidadDTO -> habilidadDTO.getTipo().substring(0, 1).toUpperCase() + habilidadDTO.getTipo().substring(1).toLowerCase()).setHeader("Tipo").setFlexGrow(1).setWidth("12%");
        gridHabilidades.getStyle().set("border-radius", "12px");
        gridHabilidades.getStyle().set("overflow", "hidden");

        gridHabilidades.getColumns().forEach(column -> column.setResizable(true));

        List<HabilidadDTO> habilidadesVoluntario = new ArrayList<>();
        for (Long idHabilidad : voluntario.getIdHabilidades()) {
            for(HabilidadDTO habilidad : habilidades){
                if(habilidad.getIdHabilidad().equals(idHabilidad)){
                    habilidadesVoluntario.add(habilidad);
                }
            }
        }
        gridHabilidades.setItems(habilidadesVoluntario);
        return gridHabilidades;
    }

    private Grid<CategoriaDTO> generarGridCategorias(VoluntarioDTO voluntario) {
        Grid<CategoriaDTO> gridCategorias = new Grid<>(CategoriaDTO.class, false);
        gridCategorias.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);
        gridCategorias.setSizeFull();
        gridCategorias.addColumn(CategoriaDTO::getNombre).setHeader("Nombre").setFlexGrow(1).setWidth("45%");
        gridCategorias.addColumn(CategoriaDTO::getDescripcion).setHeader("Descripción").setFlexGrow(1).setWidth("55%");
        gridCategorias.getStyle().set("border-radius", "12px");
        gridCategorias.getStyle().set("overflow", "hidden");

        gridCategorias.getColumns().forEach(column -> column.setResizable(true));

        List<CategoriaDTO> categoriasVoluntario = new ArrayList<>();
        for (Long idCategoria : voluntario.getIdCategorias()) {
            for(CategoriaDTO categoria : categorias){
                if(categoria.getIdCategoria().equals(idCategoria)){
                    categoriasVoluntario.add(categoria);
                }
            }
        }
        gridCategorias.setItems(categoriasVoluntario);
        return gridCategorias;
    }

    private Grid<TareaDTO> generarGridTareas(VoluntarioDTO voluntario) {
        Grid<TareaDTO> gridTareas = new Grid<>(TareaDTO.class, false);
        gridTareas.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);
        gridTareas.setSizeFull();
        gridTareas.addColumn(TareaDTO::getTitulo).setHeader("Nombre").setFlexGrow(1).setWidth("35%");
        gridTareas.addColumn(TareaDTO::getDescripcion).setHeader("Descripción").setFlexGrow(1).setWidth("50%");
        gridTareas.addColumn(TareaDTO::getEstado).setHeader("Estado").setFlexGrow(1).setWidth("15%");
        gridTareas.getStyle().set("border-radius", "12px");
        gridTareas.getStyle().set("overflow", "hidden");

        gridTareas.getColumns().forEach(column -> column.setResizable(true));

        List<TareaDTO> tareasVoluntario = new ArrayList<>();
        for (Long idTarea : voluntario.getIdTareas()) {
            TareaDTO tareaDTO = BackendService.getFromBackend(BackendService.BACKEND+"/api/tareas/ligera/"+idTarea, new ParameterizedTypeReference<TareaDTO>(){}).getData();
            tareasVoluntario.add(tareaDTO);
        }
        gridTareas.setItems(tareasVoluntario);
        return gridTareas;
    }

    private VerticalLayout generarHeaderTexto(String texto){
        VerticalLayout layout = new VerticalLayout();
        layout.add(new Div(texto));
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

