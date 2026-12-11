public class Animal {
    private String name;
    private Integer age;
    private Boolean isHungry;

    public Animal(String name, Integer age, Boolean isHungry) {
        setName(name);
        setAge(age);
        setIsHungry(isHungry);
    }

    public void sleep() {
        System.out.println(name + " is sleeping");
        isHungry = true;
    }

    public void eat() {
        if (getIsHungry()) {
            isHungry = false;
            System.out.println(name + " is eating");
        }
        else {System.out.println(name + " isn't hungry");}
    }

    public void makeSound() {
        System.out.println(name + " makes a sound");
    }

    public String getName() {
        return this.name;
    }

    public Integer getAge() {
        return this.age;
    }

    public Boolean getIsHungry() {
        return this.isHungry;
    }

    public void setName(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Empty input");
        } else {this.name = name;}
    }

    public void setAge(Integer age) {
        if (age > 0) this.age = age;
        else throw new IllegalArgumentException("Invalid age");
    }

    public void setIsHungry(Boolean isHungry) {
        this.isHungry = isHungry;
    }

    public String getInfo() {
        return "Name: " + name + "\nAge: " + age;
    }
}