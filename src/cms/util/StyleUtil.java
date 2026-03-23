package cms.util;

import atlantafx.base.theme.Styles;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Centralised styling + UI-component factory for CMS v3.
 */
public final class StyleUtil {

    // ── PrimerLight palette ───────────────────────────────────────────────────
    public static final String SIDEBAR_BG      = "#eef2f7";   // light blue-grey
    public static final String SIDEBAR_HOVER   = "#dde5f0";
    public static final String SIDEBAR_ACTIVE  = "#ccd6e8";
    public static final String SIDEBAR_BORDER  = "#cdd5e0";
    public static final String SIDEBAR_TEXT    = "#24292f";
    public static final String SIDEBAR_MUTED   = "#656d76";

    public static final String ACCENT          = "#0969da";
    public static final String ACCENT_LIGHT    = "#ddf4ff";
    public static final String ACCENT_MUTED    = "#54aeff";
    public static final String DANGER          = "#cf222e";
    public static final String DANGER_LIGHT    = "#ffebe9";
    public static final String SUCCESS         = "#1a7f37";
    public static final String SUCCESS_LIGHT   = "#dafbe1";
    public static final String WARNING         = "#9a6700";
    public static final String WARNING_LIGHT   = "#fff8c5";
    public static final String NEUTRAL         = "#6e7781";
    public static final String NEUTRAL_LIGHT   = "#f6f8fa";
    public static final String BORDER_DEFAULT  = "#d0d7de";
    public static final String BORDER_MUTED    = "#eaeef2";
    public static final String BG_DEFAULT      = "#ffffff";
    public static final String BG_SUBTLE       = "#f6f8fa";
    public static final String FG_DEFAULT      = "#1f2328";
    public static final String FG_MUTED        = "#6e7781";

    // ── Stat-card accent colours ──────────────────────────────────────────────
    public static final String STAT_BLUE   = "#ddf4ff";
    public static final String STAT_GREEN  = "#dafbe1";
    public static final String STAT_ORANGE = "#fff1e5";
    public static final String STAT_PURPLE = "#f5f0ff";

    // ── Sidebar (LIGHT) ───────────────────────────────────────────────────────
    public static final String SIDEBAR_STYLE =
        "-fx-background-color:" + SIDEBAR_BG + ";" +
        "-fx-border-color:" + SIDEBAR_BORDER + ";" +
        "-fx-border-width:0 1 0 0;";

    public static Button navBtn(String label, FontAwesomeSolid icon) {
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(14); fi.setIconColor(Color.web(SIDEBAR_TEXT));
        Button b = new Button("  " + label, fi);
        b.setMaxWidth(Double.MAX_VALUE);
        String base =
            "-fx-background-color:transparent;" +
            "-fx-text-fill:" + SIDEBAR_TEXT + ";" +
            "-fx-font-size:13px;" +
            "-fx-alignment:CENTER_LEFT;" +
            "-fx-padding:9 14 9 14;" +
            "-fx-background-radius:7;" +
            "-fx-cursor:hand;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(base.replace("transparent", SIDEBAR_HOVER)));
        b.setOnMouseExited(e  -> b.setStyle(base));
        return b;
    }

    public static Button logoutBtn() {
        FontIcon fi = new FontIcon(FontAwesomeSolid.SIGN_OUT_ALT);
        fi.setIconSize(14); fi.setIconColor(Color.web(DANGER));
        Button b = new Button("  Sign Out", fi);
        b.setMaxWidth(Double.MAX_VALUE);
        String base =
            "-fx-background-color:transparent;" +
            "-fx-text-fill:" + DANGER + ";" +
            "-fx-font-size:13px;" +
            "-fx-alignment:CENTER_LEFT;" +
            "-fx-padding:9 14 9 14;" +
            "-fx-background-radius:7;" +
            "-fx-cursor:hand;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(base.replace("transparent", DANGER_LIGHT)));
        b.setOnMouseExited(e  -> b.setStyle(base));
        return b;
    }

    // ── Cards ────────────────────────────────────────────────────────────────
    public static final String CARD =
        "-fx-background-color:white;" +
        "-fx-background-radius:10;" +
        "-fx-border-color:" + BORDER_DEFAULT + ";" +
        "-fx-border-radius:10;" +
        "-fx-border-width:1;" +
        "-fx-effect:dropshadow(gaussian,rgba(31,35,40,.06),8,0,0,2);";

    // ── Stat card ─────────────────────────────────────────────────────────────
    public static class StatCard extends VBox {
        public final Label valueLabel;
        public StatCard(String title, String initVal,
                        FontAwesomeSolid icon, String bgColor, String iconColor) {
            FontIcon fi = new FontIcon(icon);
            fi.setIconSize(22); fi.setIconColor(Color.web(iconColor));
            StackPane iconBox = new StackPane(fi);
            iconBox.setMinSize(46,46); iconBox.setMaxSize(46,46);
            iconBox.setStyle("-fx-background-color:"+bgColor+";-fx-background-radius:10;");
            valueLabel = new Label(initVal);
            valueLabel.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:"+FG_DEFAULT+";");
            Label titLbl = new Label(title);
            titLbl.setStyle("-fx-font-size:12px;-fx-text-fill:"+FG_MUTED+";");
            VBox text = new VBox(2, valueLabel, titLbl);
            HBox row = new HBox(14, iconBox, text);
            row.setAlignment(Pos.CENTER_LEFT);
            getChildren().add(row);
            setStyle(CARD);
            setPadding(new Insets(18,20,18,20));
            HBox.setHgrow(this, Priority.ALWAYS);
        }
    }

    // ── Buttons ──────────────────────────────────────────────────────────────
    public static Button accentBtn(String label, FontAwesomeSolid icon) {
        Button b = new Button(label, fi(icon, 13, Color.WHITE));
        b.getStyleClass().add(Styles.ACCENT); return b;
    }
    public static Button outlineBtn(String label, FontAwesomeSolid icon) {
        Button b = new Button(label, fi(icon, 13, Color.web(ACCENT)));
        b.getStyleClass().add(Styles.BUTTON_OUTLINED); return b;
    }
    public static Button dangerBtn(String label, FontAwesomeSolid icon) {
        Button b = new Button(label, fi(icon, 12, Color.WHITE));
        b.getStyleClass().addAll(Styles.DANGER, Styles.SMALL); return b;
    }
    public static Button successBtn(String label, FontAwesomeSolid icon) {
        Button b = new Button(label, fi(icon, 12, Color.WHITE));
        b.getStyleClass().addAll(Styles.SUCCESS, Styles.SMALL); return b;
    }

    // ── Labels & Badges ──────────────────────────────────────────────────────
    public static HBox sectionHeader(String text, FontAwesomeSolid icon, String color) {
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(15); fi.setIconColor(Color.web(color));
        Label l = new Label(text, fi);
        l.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:"+FG_DEFAULT+";-fx-graphic-text-gap:8;");
        return new HBox(l);
    }

    public static Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:"+FG_DEFAULT+";");
        return l;
    }

    public static Label badge(String text, String bgColor, String textColor) {
        Label l = new Label(text);
        l.setStyle("-fx-background-color:"+bgColor+";-fx-text-fill:"+textColor+";" +
                   "-fx-font-size:11px;-fx-font-weight:bold;" +
                   "-fx-background-radius:20;-fx-padding:3 10 3 10;");
        return l;
    }

    public static Label badge(String text, boolean success) {
        return success
            ? badge(text, SUCCESS_LIGHT, SUCCESS)
            : badge(text, ACCENT_LIGHT,  ACCENT);
    }

    public static StackPane avatar(String initials, String bgColor) {
        Circle c = new Circle(20);
        c.setStyle("-fx-fill:"+bgColor+";");
        Label l = new Label(initials);
        l.setStyle("-fx-text-fill:white;-fx-font-size:13px;-fx-font-weight:bold;");
        return new StackPane(c, l);
    }

    /** CMS Logo block: cap icon + "CMS" wordmark. */
    public static HBox cmsLogo(int capSize, int fontSize, String iconColor, String textColor) {
        FontIcon cap = new FontIcon(FontAwesomeSolid.GRADUATION_CAP);
        cap.setIconSize(capSize); cap.setIconColor(Color.web(iconColor));
        Label name = new Label("CMS");
        name.setStyle("-fx-font-size:"+fontSize+"px;-fx-font-weight:900;" +
                      "-fx-text-fill:"+textColor+";-fx-letter-spacing:2;");
        HBox logo = new HBox(8, cap, name);
        logo.setAlignment(Pos.CENTER_LEFT);
        return logo;
    }

    public static Separator sidebarSep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:"+SIDEBAR_BORDER+";");
        VBox.setMargin(s, new Insets(4, 0, 4, 0));
        return s;
    }

    private static Label navSectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:"+SIDEBAR_MUTED+";-fx-padding:6 0 2 14;");
        return l;
    }
    public static Label sidebarSectionLabel(String text) { return navSectionLabel(text); }

    // ── Icons ────────────────────────────────────────────────────────────────
    public static FontIcon fi(FontAwesomeSolid icon, int size, Color color) {
        FontIcon fi = new FontIcon(icon); fi.setIconSize(size); fi.setIconColor(color); return fi;
    }
    public static FontIcon fi(FontAwesomeSolid icon, int size) {
        return fi(icon, size, Color.web(NEUTRAL));
    }
    public static FontIcon fi(FontAwesomeSolid icon, int size, String hex) {
        return fi(icon, size, Color.web(hex));
    }

    private StyleUtil() {}
}
