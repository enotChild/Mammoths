package mammoths.simulation;

import mammoths.util.Config;

/**
 * Sliders of the model; start values come from mammoths.properties.
 */
public class Parameters {
    private int numberOfHumans = Config.getInt("default.numberOfHumans");
    private int numberOfMammoths = Config.getInt("default.numberOfMammoths");
    private double humanSpeed = Config.getDouble("default.humanSpeed");
    private double mammothSpeed = Config.getDouble("default.mammothSpeed");
    private double humanBirthRate = Config.getDouble("default.humanBirthRate");
    private double mammothBirthRate = Config.getDouble("default.mammothBirthRate");
    private double oddsOfKilling = Config.getDouble("default.oddsOfKilling");
    private double climateChangeDecayChance = Config.getDouble("default.climateChangeDecayChance");

    public int getNumberOfHumans() {return numberOfHumans;}
    public int getNumberOfMammoths() {return numberOfMammoths;}
    public double getHumanSpeed() {return humanSpeed;}
    public double getMammothSpeed() {return mammothSpeed;}
    public double getHumanBirthRate() {return humanBirthRate;}
    public double getMammothBirthRate() {return mammothBirthRate;}
    public double getOddsOfKilling() {return oddsOfKilling;}
    public double getClimateChangeDecayChance() {return climateChangeDecayChance;}

    public void setNumberOfHumans(int v) {this.numberOfHumans = v;}
    public void setNumberOfMammoths(int v) {this.numberOfMammoths = v;}
    public void setHumanSpeed(double v) {this.humanSpeed = v;}
    public void setMammothSpeed(double v) {this.mammothSpeed = v;}
    public void setHumanBirthRate(double v) {this.humanBirthRate = v;}
    public void setMammothBirthRate(double v) {this.mammothBirthRate = v;}
    public void setOddsOfKilling(double v) {this.oddsOfKilling = v;}
    public void setClimateChangeDecayChance(double v) {this.climateChangeDecayChance = v;}
}
