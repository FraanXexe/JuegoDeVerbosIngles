package app.models;

public class Verb {
    private String infinitive;
    private String simplePast;
    private String pastParticiple;
    private String spanish;
    private String pronInfinitive;
    private String pronSimplePast;
    private String pronPastParticiple;

    public Verb(String infinitive, String simplePast, String pastParticiple,
                String spanish, String pronInfinitive, String pronSimplePast,
                String pronPastParticiple) {
        this.infinitive = infinitive;
        this.simplePast = simplePast;
        this.pastParticiple = pastParticiple;
        this.spanish = spanish;
        this.pronInfinitive = pronInfinitive;
        this.pronSimplePast = pronSimplePast;
        this.pronPastParticiple = pronPastParticiple;
    }

    // Getters
    public String getInfinitive() { return infinitive; }
    public String getSimplePast() { return simplePast; }
    public String getPastParticiple() { return pastParticiple; }
    public String getSpanish() { return spanish; }
    public String getPronInfinitive() { return pronInfinitive; }
    public String getPronSimplePast() { return pronSimplePast; }
    public String getPronPastParticiple() { return pronPastParticiple; }

    // Setters (necesarios para editVerb)
    public void setInfinitive(String infinitive) { this.infinitive = infinitive; }
    public void setSimplePast(String simplePast) { this.simplePast = simplePast; }
    public void setPastParticiple(String pastParticiple) { this.pastParticiple = pastParticiple; }
    public void setSpanish(String spanish) { this.spanish = spanish; }
    public void setPronInfinitive(String pronInfinitive) { this.pronInfinitive = pronInfinitive; }
    public void setPronSimplePast(String pronSimplePast) { this.pronSimplePast = pronSimplePast; }
    public void setPronPastParticiple(String pronPastParticiple) { this.pronPastParticiple = pronPastParticiple; }
}



/*
public class Verb {
    private String infinitive;
    private String simplePast;
    private String pastParticiple;
    private String spanish;
    private String pronInfinitive;
    private String pronSimplePast;
    private String pronPastParticiple;

    // REEMPLAZAR el constructor existente con este:
    public Verb(String infinitive, String simplePast, String pastParticiple, String spanish,
                String pronInfinitive, String pronSimplePast, String pronPastParticiple) {
        this.infinitive = infinitive;
        this.simplePast = simplePast;
        this.pastParticiple = pastParticiple;
        this.spanish = spanish;
        this.pronInfinitive = pronInfinitive;
        this.pronSimplePast = pronSimplePast;
        this.pronPastParticiple = pronPastParticiple;
    }

    // Todos los getters y setters existentes...
    public String getInfinitive() { return infinitive; }
    public void setInfinitive(String infinitive) { this.infinitive = infinitive; }

    public String getSimplePast() { return simplePast; }
    public void setSimplePast(String simplePast) { this.simplePast = simplePast; }

    public String getPastParticiple() { return pastParticiple; }
    public void setPastParticiple(String pastParticiple) { this.pastParticiple = pastParticiple; }

    public String getSpanish() { return spanish; }
    public void setSpanish(String spanish) { this.spanish = spanish; }

    // AGREGAR estos getters y setters:
    public String getPronInfinitive() { return pronInfinitive; }
    public void setPronInfinitive(String pronInfinitive) { this.pronInfinitive = pronInfinitive; }

    public String getPronSimplePast() { return pronSimplePast; }
    public void setPronSimplePast(String pronSimplePast) { this.pronSimplePast = pronSimplePast; }

    public String getPronPastParticiple() { return pronPastParticiple; }
    public void setPronPastParticiple(String pronPastParticiple) { this.pronPastParticiple = pronPastParticiple; }
}

 */
