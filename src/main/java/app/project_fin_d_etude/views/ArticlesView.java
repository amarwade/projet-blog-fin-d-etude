package app.project_fin_d_etude.views;

import java.util.List;
import java.util.concurrent.Executor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

import app.project_fin_d_etude.components.BlogPostCard;
import app.project_fin_d_etude.layout.MainLayout;
import app.project_fin_d_etude.model.Post;
import app.project_fin_d_etude.presenter.PostPresenter;
import app.project_fin_d_etude.utils.VaadinUtils;

/**
 * Vue affichant la liste des articles (posts) avec pagination. Les posts sont
 * affichés automatiquement après chargement.
 */
@Route(value = "articles", layout = MainLayout.class)
@PageTitle("Articles")
@AnonymousAllowed
public class ArticlesView extends VerticalLayout implements PostPresenter.PostView {

    private static final Logger logger = LoggerFactory.getLogger(ArticlesView.class);
    private static final String NO_ARTICLES = "Aucun article trouvé.";
    private static final String LOADING_ARTICLES = "Chargement des articles...";
    private static final String SEARCH_PLACEHOLDER = "Titre de l'article";
    private static final int PAGE_SIZE = 9;

    private final PostPresenter postPresenter;
    private final FlexLayout gridContainer = new FlexLayout();
    private String currentKeyword = "";
    private int currentPage = 0;
    private VerticalLayout loader;
    private Button previousPageButton;
    private Button nextPageButton;
    private Paragraph pageIndicator;
    private HorizontalLayout paginationControls;
    private long loadRequestId;
    @Autowired
    private Executor taskExecutor;

    /**
     * Constructeur de la vue Articles. Les posts sont chargés et affichés
     * automatiquement à l'initialisation.
     */
    @Autowired
    public ArticlesView(PostPresenter postPresenter) {
        this.postPresenter = postPresenter;
        this.postPresenter.setView(this);
        configureLayout();

        add(createMainSection());

        // Barre de recherche centrée dans un conteneur
        VerticalLayout searchBarContainer = new VerticalLayout(createSearchBar());
        searchBarContainer.setWidthFull();
        searchBarContainer.setAlignItems(Alignment.CENTER);
        searchBarContainer.addClassName("articles-search-bar-container");
        searchBarContainer.getStyle().remove("margin-top");
        searchBarContainer.getStyle().remove("margin-bottom");

        add(searchBarContainer);

        gridContainer.setWidthFull();
        gridContainer.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        gridContainer.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        gridContainer.addClassName("articles-grid");
        gridContainer.getStyle().clear();
        gridContainer.getStyle()
                .set("max-width", "100%")
                .set("margin", "0px auto 0 auto")
                .set("padding", "0px")
                .set("box-sizing", "border-box")
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("justify-content", "center");
        gridContainer.getStyle().set("box-sizing", "border-box");
        add(gridContainer);
        add(createPaginationControls());
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (attachEvent.isInitialAttach()) {
            loadPage(0, currentKeyword);
        }
    }

    private VerticalLayout createMainSection() {
        final VerticalLayout mainSection = VaadinUtils.createSection("100%", FlexComponent.Alignment.CENTER);
        mainSection.addClassNames(
                LumoUtility.Padding.Vertical.LARGE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST
        );
        mainSection.add(VaadinUtils.createSeparator("80%"));
        mainSection.add(createMainTitle());
        mainSection.add(VaadinUtils.createSeparator("80%"));
        return mainSection;
    }

    private H3 createMainTitle() {
        final H3 title = new H3("ARTICLES");
        title.addClassNames(
                LumoUtility.FontSize.XXXLARGE,
                LumoUtility.TextColor.PRIMARY,
                LumoUtility.TextAlignment.CENTER,
                LumoUtility.Margin.Bottom.MEDIUM,
                LumoUtility.FontWeight.BOLD
        );
        return title;
    }

    /**
     * Configure le layout principal de la vue.
     */
    private void configureLayout() {
        setSizeFull();
        addClassNames(LumoUtility.Background.CONTRAST_5);
        gridContainer.setWidthFull();
    }

    /**
     * Crée la barre de recherche d'articles.
     */
    private HorizontalLayout createSearchBar() {
        TextField searchField = new TextField();
        searchField.setPlaceholder(SEARCH_PLACEHOLDER);
        searchField.setWidth("350px");
        searchField.getStyle().set("border-radius", "10px").set("padding", "8px");
        searchField.setClearButtonVisible(true);

        Button searchButton = new Button("RECHERCHER", e -> {
            loadPage(0, searchField.getValue().trim());
        });
        searchButton.getStyle().set("background", "#6c63ff").set("color", "white");
        searchButton.getStyle().set("margin-left", "10px");

        HorizontalLayout searchBar = new HorizontalLayout(searchField, searchButton);
        searchBar.setAlignItems(Alignment.CENTER);
        searchBar.setWidthFull();
        searchBar.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        searchField.setWidthFull();
        searchField.setMaxWidth("350px");
        return searchBar;
    }

    private HorizontalLayout createPaginationControls() {
        previousPageButton = new Button("Précédent", event -> loadPage(currentPage - 1, currentKeyword));
        nextPageButton = new Button("Suivant", event -> loadPage(currentPage + 1, currentKeyword));
        previousPageButton.setEnabled(false);
        nextPageButton.setEnabled(false);
        pageIndicator = new Paragraph(" ");

        paginationControls = new HorizontalLayout(previousPageButton, pageIndicator, nextPageButton);
        paginationControls.setAlignItems(Alignment.CENTER);
        paginationControls.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        paginationControls.setWidthFull();
        paginationControls.setVisible(false);
        return paginationControls;
    }

    private void loadPage(int page, String keyword) {
        if (page < 0) {
            return;
        }
        UI ui = getUI().orElse(null);
        if (ui == null) {
            logger.error("Impossible de charger les articles : contexte UI introuvable");
            return;
        }

        currentKeyword = keyword == null ? "" : keyword;
        String requestedKeyword = currentKeyword;
        long requestId = ++loadRequestId;
        showLoader();
        paginationControls.setVisible(false);

        taskExecutor.execute(() -> {
            try {
                Page<Post> result = postPresenter.searchPosts(requestedKeyword, page, PAGE_SIZE);
                ui.access(() -> {
                    if (requestId != loadRequestId) {
                        return;
                    }
                    hideLoader();
                    currentPage = result.getNumber();
                    renderPosts(result.getContent());
                    previousPageButton.setEnabled(result.hasPrevious());
                    nextPageButton.setEnabled(result.hasNext());
                    pageIndicator.setText(result.getTotalPages() == 0
                            ? "0 article"
                            : "Page " + (currentPage + 1) + " sur " + result.getTotalPages());
                    paginationControls.setVisible(true);
                });
            } catch (Exception e) {
                logger.error("Erreur lors du chargement des articles", e);
                ui.access(() -> {
                    if (requestId != loadRequestId) {
                        return;
                    }
                    hideLoader();
                    renderError("Impossible de charger les articles.");
                    Button retryButton = new Button("Réessayer", event -> loadPage(page, requestedKeyword));
                    gridContainer.add(retryButton);
                });
            }
        });
    }

    private void renderPosts(List<Post> posts) {
        gridContainer.removeAll();
        if (posts == null || posts.isEmpty()) {
            Paragraph emptyMessage = new Paragraph(NO_ARTICLES);
            emptyMessage.addClassNames(
                    LumoUtility.TextColor.SECONDARY,
                    LumoUtility.TextAlignment.CENTER,
                    LumoUtility.FontSize.LARGE,
                    LumoUtility.Margin.Top.XLARGE
            );
            gridContainer.add(emptyMessage);
            return;
        }
        posts.forEach(post -> gridContainer.add(new BlogPostCard(post)));
    }

    private void renderError(String message) {
        gridContainer.removeAll();
        Paragraph errorMessage = new Paragraph(message);
        errorMessage.addClassNames(LumoUtility.TextColor.ERROR, LumoUtility.TextAlignment.CENTER);
        gridContainer.add(errorMessage);
    }

    /**
     * Affiche la liste des posts dans le conteneur principal. Appelée
     * automatiquement après chargement des posts.
     */
    @Override
    public void afficherPosts(List<Post> posts) {
        getUI().ifPresent(ui -> ui.access(() -> {
            renderPosts(posts);
        }));
    }

    private void showLoader() {
        if (loader == null) {
            loader = new VerticalLayout();
            loader.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
            loader.setAlignItems(Alignment.CENTER);
            loader.getStyle().set("padding", "50px");
            ProgressBar progress = new ProgressBar();
            progress.setIndeterminate(true);
            loader.add(new H3(LOADING_ARTICLES), progress);
        }
        if (loader.getParent().isEmpty()) {
            add(loader);
        }
        gridContainer.setVisible(false);
    }

    private void hideLoader() {
        if (loader != null && loader.getParent().isPresent()) {
            remove(loader);
        }
        gridContainer.setVisible(true);
    }

    @Override
    public void afficherErreur(final String erreur) {
        getUI().ifPresent(ui -> ui.access(() -> {
            renderError("Erreur : " + erreur);
        }));
    }

    // ... autres méthodes d'interface non utilisées
    @Override
    public void afficherPost(Post post) {
    }

    @Override
    public void viderFormulaire() {
    }

    @Override
    public void afficherMessage(String message) {
    }

    @Override
    public void redirigerVersDetail(Long postId) {
    }
}
