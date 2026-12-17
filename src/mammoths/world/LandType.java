package mammoths.world;

public enum LandType {
    LAND('X'),
    OCEAN('.'),
    COMMENTS('#');
    public final char name;
    LandType(char name) {
        this.name = name;
    }

    @Override
    public String toString() {return  this.name();}


}
