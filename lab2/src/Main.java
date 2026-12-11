void main() {
    BankBranchDirector director = new BankBranchDirector();
    Builder builder = new BankBranchBuilder();

    BankBranch standard = director.buildStandardBranch(builder, "15 Tverskaya Street, Moscow");
    BankBranch flagship = director.buildFlagshipBranch(builder, "42 Nevsky Prospect, Saint Petersburg");
    BankBranch micro = director.buildMicroBranch(builder, "28 Lenin Street, Yekaterinburg");

    BankBranch custom = builder
            .address("10 Krasnaya Street, Krasnodar")
            .employeeCount(6)
            .budget(600_000)
            .salary(6_500)
            .vault(150_000)
            .build();

    System.out.println(standard.getInfo());
    System.out.println(flagship.getInfo());
    System.out.println(micro.getInfo());
    System.out.println(custom.getInfo());
}
