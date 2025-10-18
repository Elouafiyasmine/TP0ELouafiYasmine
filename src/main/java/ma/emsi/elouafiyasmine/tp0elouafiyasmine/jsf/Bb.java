package ma.emsi.elouafiyasmine.tp0elouafiyasmine.jsf;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Named
@ViewScoped
public class Bb implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roleSysteme;
    private boolean roleSystemeChangeable = true;
    private List<SelectItem> listeRolesSysteme;

    private String question;
    private String reponse;
    private StringBuilder conversation = new StringBuilder();

    @Inject
    private FacesContext facesContext;

    public Bb() {}

    @PostConstruct
    private void init() {
        getRolesSysteme();
        if (listeRolesSysteme != null && !listeRolesSysteme.isEmpty()) {
            this.roleSysteme = (String) listeRolesSysteme.get(0).getValue();
        }
    }

    // Getters/Setters
    public String getRoleSysteme() { return roleSysteme; }
    public void setRoleSysteme(String roleSysteme) { this.roleSysteme = roleSysteme; }
    public boolean isRoleSystemeChangeable() { return roleSystemeChangeable; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getReponse() { return reponse; }
    public void setReponse(String reponse) { this.reponse = reponse; }
    public String getConversation() { return conversation.toString(); }
    public void setConversation(String conversation) { this.conversation = new StringBuilder(conversation); }

    /**
     * Envoi avec TRAITEMENT PERSONNEL:
     * - ACRO (acronyme)
     * - INVERSE (ordre des mots inversé)
     * - MIROIR (chaîne inversée)
     */
    public String envoyer() {
        String q = (question == null) ? "" : question.trim();
        if (q.isBlank()) {
            addError("Texte question vide", "Il manque le texte de la question");
            return null;
        }

        StringBuilder r = new StringBuilder("||");
        if (this.conversation.isEmpty()) {
            String roleHeader = (roleSysteme == null) ? "" : roleSysteme.toUpperCase(Locale.FRENCH);
            r.append(roleHeader).append("\n");
            this.roleSystemeChangeable = false;
        }

        String corps = traitementPersonnel(q);
        r.append(corps).append("||");
        this.reponse = r.toString();

        appendToConversation(q, this.reponse);
        return null;
    }

    public String nouveauChat() { return "index"; }

    private void appendToConversation(String q, String r) {
        this.conversation
                .append("== User:\n").append(q).append("\n")
                .append("== Serveur:\n").append(r).append("\n");
    }

    private void addError(String summary, String detail) {
        if (facesContext != null) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail));
        }
    }

    // ===================== TRAITEMENT PERSONNEL =====================
    private String traitementPersonnel(String input) {
        // Normalisation légère (trim + espaces)
        String cleaned = input.replaceAll("\\s+", " ").trim();

        // ACRO : on enlève diacritiques pour mieux isoler les lettres
        String noAccents = removeDiacritics(cleaned).toLowerCase(Locale.FRENCH);
        Set<String> stop = frenchStopwords();

        List<String> words = Arrays.stream(noAccents.split("\\s+"))
                .filter(w -> w.length() >= 3 && !stop.contains(w))
                .collect(Collectors.toList());

        String acro = words.stream()
                .map(w -> String.valueOf(Character.toUpperCase(w.charAt(0))))
                .collect(Collectors.joining());

        // INVERSE : inverse l'ordre des mots de la question d'origine (en gardant accents)
        String inverse = reverseWordOrder(cleaned);

        // MIROIR : inverse tous les caractères
        String miroir = new StringBuilder(cleaned).reverse().toString();

        return "ACRO: " + (acro.isEmpty() ? "(aucune lettre significative)" : acro) + "\n"
                + "INVERSE: " + inverse + "\n"
                + "MIROIR: " + miroir;
    }

    private String reverseWordOrder(String s) {
        if (s.isBlank()) return s;
        List<String> parts = Arrays.asList(s.split("\\s+"));
        Collections.reverse(parts);
        return String.join(" ", parts);
    }

    private String removeDiacritics(String s) {
        String nfd = Normalizer.normalize(s, Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{M}+", "");
    }

    private Set<String> frenchStopwords() {
        // Petit set de stopwords courants (liste courte pour rester “perso” et simple)
        return new HashSet<>(Arrays.asList(
                "le","la","les","un","une","des","de","du","au","aux","en","et","ou","a","à","dans",
                "pour","par","sur","avec","sans","se","ce","cet","cette","ces","est","suis","es","sommes",
                "etes","êtes","sont","que","qui","quoi","quand","ou","où","comment","pourquoi","mon","ma","mes",
                "ton","ta","tes","son","sa","ses","notre","nos","votre","vos","leur","leurs","y","d","l","j",
                "ne","pas","plus","moins","tre","être","ai","as","avons","avez","ont","il","elle","on","nous","vous","ils","elles"
        ));
    }
    // ===============================================================

    public List<SelectItem> getRolesSysteme() {
        if (this.listeRolesSysteme == null) {
            this.listeRolesSysteme = new ArrayList<>();

            String role = """
                    You are a helpful assistant. You help the user to find the information they need.
                    If the user type a question, you answer it.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Assistant"));

            role = """
                    You are an interpreter. You translate from English to French and from French to English.
                    If the user type a French text, you translate it into English.
                    If the user type an English text, you translate it into French.
                    If the text contains only one to three words, give some examples of usage of these words in English.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Traducteur Anglais-Français"));

            role = """
                    Your are a travel guide. If the user type the name of a country or of a town,
                    you tell them what are the main places to visit in the country or the town
                    are you tell them the average price of a meal.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Guide touristique"));
        }
        return this.listeRolesSysteme;
    }
}
