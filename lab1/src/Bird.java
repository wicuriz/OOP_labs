public class Bird extends Animal {
    private Integer wingSpan;
    private Boolean isDirty;
    private String featherColor;

    public Bird(String name, Integer age, Boolean isHungry,
         Integer wingSpan, Boolean isDirty, String featherColor) {
        super(name, age, isHungry);
        setWingSpan(wingSpan);
        setIsDirty(isDirty);
        setFeatherColor(featherColor);
    }

    public void fly() {
        System.out.println(getName() + " is flying");
    }

    public void buildNest() {
        System.out.println(getName() + " built a nest");
        isDirty = true;
    }

    public void preen() {
        if (getIsDirty()) {
            isDirty = false;
            System.out.println(getName() + " cleaned its feathers");
        } else System.out.println(getName() + "'s feathers were already clean");
    }

    public Integer getWingSpan() {
        return this.wingSpan;
    }

    public String getFeatherColor() {
        return this.featherColor;
    }

    public Boolean getIsDirty() {return this.isDirty;
    }

    public void setWingSpan(Integer wingSpan) {
        if (wingSpan > 0) this.wingSpan = wingSpan;
        else throw new IllegalArgumentException("Invalid wing span");
    }

    public void setIsDirty(Boolean isDirty) {
        this.isDirty = isDirty;
    }

    public void setFeatherColor(String featherColor) {
        if (featherColor.isBlank()) {
            throw new IllegalArgumentException("Empty input");
        } else {this.featherColor = featherColor;}
    }

    @Override
    public String getInfo() {
        return super.getInfo() + "\nFeather color: " + featherColor + "\nWing span: " + wingSpan + "m";
    }
}
