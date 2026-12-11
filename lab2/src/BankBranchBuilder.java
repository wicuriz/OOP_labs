
public class BankBranchBuilder implements Builder {

    private String address;
    private int employeeCount = 1;
    private int budget = 1000000;
    private int salary = 6000;
    private int vault = 250000;

    @Override
    public BankBranchBuilder address(String address) {
        this.address = address;
        return this;
    }

    @Override
    public BankBranchBuilder employeeCount(int employeeCount) {
        this.employeeCount = employeeCount;
        return this;
    }

    @Override
    public BankBranchBuilder budget(int budget) {
        this.budget = budget;
        return this;
    }

    @Override
    public BankBranchBuilder salary(int salary) {
        this.salary = salary;
        return this;
    }

    @Override
    public BankBranchBuilder vault(int vault) {
        this.vault = vault;
        return this;
    }

    @Override
    public BankBranch build() {
        if (address == null || address.isBlank()) {
            throw new IllegalStateException("Address is required");
        }
        return new BankBranch(address, employeeCount, budget, salary, vault);
    }
}
