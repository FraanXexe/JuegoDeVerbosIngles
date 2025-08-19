package app.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Verb {
    private final StringProperty infinitive;
    private final StringProperty simplePast;
    private final StringProperty pastParticiple;
    private final StringProperty spanish;
    private final StringProperty pronInfinitive;
    private final StringProperty pronSimplePast;
    private final StringProperty pronPastParticiple;

    public Verb(String infinitive, String simplePast, String pastParticiple, String spanish,
                String pronInfinitive, String pronSimplePast, String pronPastParticiple) {
        this.infinitive = new SimpleStringProperty(infinitive);
        this.simplePast = new SimpleStringProperty(simplePast);
        this.pastParticiple = new SimpleStringProperty(pastParticiple);
        this.spanish = new SimpleStringProperty(spanish);
        this.pronInfinitive = new SimpleStringProperty(pronInfinitive);
        this.pronSimplePast = new SimpleStringProperty(pronSimplePast);
        this.pronPastParticiple = new SimpleStringProperty(pronPastParticiple);
    }

    public String getInfinitive() { return infinitive.get(); }
    public void setInfinitive(String value) { infinitive.set(value); }
    public StringProperty infinitiveProperty() { return infinitive; }

    public String getSimplePast() { return simplePast.get(); }
    public void setSimplePast(String value) { simplePast.set(value); }
    public StringProperty simplePastProperty() { return simplePast; }

    public String getPastParticiple() { return pastParticiple.get(); }
    public void setPastParticiple(String value) { pastParticiple.set(value); }
    public StringProperty pastParticipleProperty() { return pastParticiple; }

    public String getSpanish() { return spanish.get(); }
    public void setSpanish(String value) { spanish.set(value); }
    public StringProperty spanishProperty() { return spanish; }

    public String getPronInfinitive() { return pronInfinitive.get(); }
    public void setPronInfinitive(String value) { pronInfinitive.set(value); }
    public StringProperty pronInfinitiveProperty() { return pronInfinitive; }

    public String getPronSimplePast() { return pronSimplePast.get(); }
    public void setPronSimplePast(String value) { pronSimplePast.set(value); }
    public StringProperty pronSimplePastProperty() { return pronSimplePast; }

    public String getPronPastParticiple() { return pronPastParticiple.get(); }
    public void setPronPastParticiple(String value) { pronPastParticiple.set(value); }
    public StringProperty pronPastParticipleProperty() { return pronPastParticiple; }
}
