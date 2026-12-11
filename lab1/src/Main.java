void main() {
    Penguin Perry = new Penguin("Perry", 3, false, 2, false,
            "black", "Imperator", 4, false);

    Perry.eat();
    Perry.sleep();
    Perry.eat();
    Perry.makeSound();

    System.out.println("\n");

    Perry.fly();
    Perry.preen();
    Perry.buildNest();
    Perry.preen();

    System.out.println("\n");

    Perry.dive();
    Perry.catchFish();
    Perry.surface();
    Perry.catchFish();

    System.out.println("\n");

    System.out.println(Perry.getInfo());
}
