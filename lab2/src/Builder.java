public interface Builder {

    Builder address(String address);

    Builder employeeCount(int employeeCount);

    Builder budget(int budget);

    Builder salary(int salary);

    Builder vault(int vault);

    BankBranch build();
}
