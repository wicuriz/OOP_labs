public class BankBranchDirector {

    public BankBranch buildStandardBranch(Builder builder, String address) {
        return builder
                .address(address)
                .employeeCount(10)
                .budget(1000000)
                .salary(6000)
                .vault(250000)
                .build();
    }

    public BankBranch buildFlagshipBranch(Builder builder, String address) {
        return builder
                .address(address)
                .employeeCount(35)
                .budget(5000000)
                .salary(8500)
                .vault(1000000)
                .build();
    }

    public BankBranch buildMicroBranch(Builder builder, String address) {
        return builder
                .address(address)
                .employeeCount(3)
                .budget(350000)
                .salary(5000)
                .vault(100000)
                .build();
    }
}