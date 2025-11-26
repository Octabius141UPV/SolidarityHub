package com.is1102.solidarityhub.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.select.SelectVariant;
import com.vaadin.flow.theme.lumo.LumoUtility;
import lombok.Getter;

public class PaginationControls extends HorizontalLayout {
    private int totalItemCount = 0;
    private int pageCount = 1;
    @Getter
    private int pageSize = 10;
    private int currentPage = 1;

    private final Span currentPageLabel = currentPageLabel();
    private final Button firstPageButton = firstPageButton();
    private final Button lastPageButton = lastPageButton();
    private final Button goToPreviousPageButton = goToPreviousPageButton();
    private final Button goToNextPageButton = goToNextPageButton();

    private Component createPageSizeField() {
        Select<Integer> select = new Select<>();
        select.addThemeVariants(SelectVariant.LUMO_SMALL);
        select.getStyle().set("--vaadin-input-field-value-font-size", "var(--lumo-font-size-s)");
        select.setWidth("4.8rem");
        select.setItems(10, 15, 25, 50, 100);
        select.setValue(pageSize);
        select.addValueChangeListener(e -> {
            pageSize = e.getValue();
            updatePageCount();
        });
        var label = new Span("Page size");
        label.setId("page-size-label");
        label.addClassName(LumoUtility.FontSize.SMALL);
        select.setAriaLabelledBy("page-size-label");
        final HorizontalLayout layout = new HorizontalLayout(Alignment.CENTER, label, select);
        layout.setSpacing(false);
        layout.getThemeList().add("spacing-s");
        return layout;
    }

    private Runnable pageChangedListener;


    public PaginationControls() {
        setDefaultVerticalComponentAlignment(Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        setSpacing("0.3rem");
        setWidthFull();
        //addToStart(createPageSizeField());
        addToEnd(firstPageButton, goToPreviousPageButton, currentPageLabel, goToNextPageButton, lastPageButton);
    }

    private void recalculatePageCount(int totalItemCount) {
        this.totalItemCount = totalItemCount;
        updatePageCount();
    }

    private void updatePageCount() {
        if (totalItemCount == 0) {
            this.pageCount = 1; // we still want to display one page even though there are no items
        } else {
            this.pageCount = (int) Math.ceil((double) totalItemCount / pageSize);
        }
        if (currentPage > pageCount) {
            currentPage = pageCount;
        }
        updateControls();
        firePageChangedEvent();
    }

    public int calculateOffset() {
        return (currentPage - 1) * pageSize;
    }

    private void updateControls() {
        currentPageLabel.setText(String.format("Página %d de %d", currentPage, pageCount));
        firstPageButton.setEnabled(currentPage > 1);
        lastPageButton.setEnabled(currentPage < pageCount);
        goToPreviousPageButton.setEnabled(currentPage > 1);
        goToNextPageButton.setEnabled(currentPage < pageCount);
    }

    private Button firstPageButton() {
        return createIconButton(VaadinIcon.ANGLE_DOUBLE_LEFT, "Ir a la primera página", () -> currentPage = 1);
    }

    private Button lastPageButton() {
        return createIconButton(VaadinIcon.ANGLE_DOUBLE_RIGHT, "Ir a la última página", () -> currentPage = pageCount);
    }

    private Button goToNextPageButton() {
        return createIconButton(VaadinIcon.ANGLE_RIGHT, "Ir a la siguiente página", () -> currentPage++);
    }

    private Button goToPreviousPageButton() {
        return createIconButton(VaadinIcon.ANGLE_LEFT, "Ir a la página anterior", () -> currentPage--);
    }

    private Span currentPageLabel() {
        var label = new Span();
        label.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.Padding.Horizontal.SMALL);
        return label;
    }

    private Button createIconButton(VaadinIcon icon, String ariaLabel, Runnable onClickListener) {
        Button button = new Button(new Icon(icon));
        button.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        button.addClickListener(e -> {
            onClickListener.run();
            updateControls();
            firePageChangedEvent();
        });
        button.setAriaLabel(ariaLabel);
        button.getStyle().set("margin", "0px");
        button.getStyle().set("margin-top", "8px");
        return button;
    }

    private void firePageChangedEvent() {
        if (pageChangedListener != null) {
            pageChangedListener.run();
        }
    }

    public void onPageChanged(Runnable pageChangedListener) {
        this.pageChangedListener = pageChangedListener;
    }
}

/*private static Renderer<Person> createPersonRenderer() {
    return LitRenderer.<Person>of(
                    "<vaadin-horizontal-layout style=\"align-items: center;\" theme=\"spacing\">"
                            + "  <vaadin-avatar img=\"${item.pictureUrl}\" name=\"${item.fullName}\"></vaadin-avatar>"
                            + "  <span> ${item.fullName} </span>"
                            + "</vaadin-horizontal-layout>")
            .withProperty("pictureUrl", Person::getPictureUrl)
            .withProperty("fullName", Person::getFullName);
}

}*/
