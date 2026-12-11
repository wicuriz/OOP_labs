public class Penguin extends Bird{
    private String species;
    private Integer divingSpeed;
    private Boolean isUnderWater;

    public Penguin(String name, Integer age, Boolean isHungry,
            Integer wingSpan, Boolean isDirty, String featherColor,
            String species, Integer divingSpeed, Boolean isUnderWater) {
        super (name, age, isHungry, wingSpan, isDirty, featherColor);
        setSpecies(species);
        setDivingSpeed(divingSpeed);
        setIsUnderWater(isUnderWater);
    }

    public void dive() {
        if (!getIsUnderWater()) {
            System.out.println(getName() + " dove at " + divingSpeed + "km/h");
            isUnderWater = false;
        } else {
            System.out.println(getName() + " is already under water");
        }
    }

    public void surface() {
        if (getIsUnderWater()) {
            System.out.println(getName() + " emerged from water");
            isUnderWater = true;
        } else {
            System.out.println(getName() + " is already on the surface");
        }
    }

    public void catchFish() {
        if (getIsUnderWater()) {
            System.out.println(getName() + " caught a fish");
            eat();
        }
        else System.out.println(getName() + " can't catch a fish on the surface");
    }

    public Integer getDivingSpeed() {
        return divingSpeed;
    }

    public Boolean getIsUnderWater() {
        return isUnderWater;
    }

    public String getSpecies() {
        return species;
    }

    public void setDivingSpeed(Integer divingSpeed) {
        if (divingSpeed > 0) this.divingSpeed = divingSpeed;
        else throw new IllegalArgumentException("Invalid speed");
    }

    public void setSpecies(String species) {
        if (species.isBlank()) {
            throw new IllegalArgumentException("Empty input");
        } else {this.species = species;}
    }

    public void setIsUnderWater(Boolean isUnderWater) {
        this.isUnderWater = isUnderWater;
    }

    @Override
    public String getInfo() {
        return super.getInfo() + "\nSpecies: " + species + " penguin";
    }

    @Override
    public void fly() {
        System.out.println("Penguins can't fly");
    }
}
