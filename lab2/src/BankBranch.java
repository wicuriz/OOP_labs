public class BankBranch {
    private String address;
    private int employeeCount;
    private int budget;
    private int salary;
    private int vault;

    public BankBranch(String address, int employeeCount, int budget, int salary, int vault) {
        setAddress(address);
        setEmployeeCount(employeeCount);
        setBudget(budget);
        setSalary(salary);
        setVault(vault);
    }

    public void hire(int count) {
        if (count > 0) {
            employeeCount += count;
            budget -= salary * count;
            if (budget < 0) rebudget(1000000);
        }
        else throw new IllegalArgumentException("Invalid employee count");
    }

    public void layoff(int count) {
        if (count >= employeeCount) {
            System.out.println("Can't fire everyone");
        }
        else if (count > 0) {
            employeeCount -= count;
            budget += salary * count;
        }
        else throw new IllegalArgumentException("Invalid employee count");
    }

    public void payRaise(int raise) {
        if (raise > 0) {
            salary += raise;
            budget -= raise * employeeCount;
            if (budget < 0) rebudget(1000000);
        }
        else throw new IllegalArgumentException("Invalid pay raise");
    }

    public void payCut(int cut) {
        if (cut > salary) {
            System.out.println("Cut too big");
        }
        else if (cut > 0) {
            salary -= cut;
            budget += cut * employeeCount;
        }
        else throw new IllegalArgumentException("Invalid pay cut");
    }

    public void withdraw(int sum) {
        if (sum > 0) {
            if (sum < vault) {
                vault -= sum;
                System.out.println("Customer withdrew " + sum + "$");
            }
            else {
                restock();
                System.out.println("Withdrawal denied, vault restocked");
            }
        }
        else throw new IllegalArgumentException("Invalid sum");
    }

    public void restock() {
        vault = 250000;
    }

    public void rebudget(int budget) {
        if (budget > 0) {
            this.budget = budget;
            System.out.println("New budget remaining - " + budget + "$");
        }
        else throw new IllegalArgumentException("Invalid budget");
    }

    public void setAddress(String adress) {
        if (adress.isBlank()) {
            throw new IllegalArgumentException("Empty input");
        } else {this.address = adress;}
    }

    public void setEmployeeCount(int count) {
        if (count > 0) employeeCount = count;
        else throw new IllegalArgumentException("Invalid employee count");
    }

    public void setBudget(int budget) {
        if (budget >= 0) this.budget = budget;
        else throw new IllegalArgumentException("Invalid budget");
    }

    public void setSalary(int salary) {
        if (salary > 0) this.salary = salary;
        else throw new IllegalArgumentException("Invalid salary");
    }

    public void setVault(int vault) {
        if (vault >= 0) this.vault = vault;
        else throw new IllegalArgumentException("Invalid vault money");
    }

    public String getAddress() {
        return address;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public int getBudget() {
        return budget;
    }

    public int getSalary() {
        return salary;
    }

    public int getVault() {
        return vault;
    }

    public String getInfo() {
        return "BankBranch{" +
                "address='" + address + '\'' +
                ", employeeCount=" + employeeCount +
                ", budget=" + budget + "$" +
                ", salary=" + salary + "$" +
                ", vault=" + vault + "$" +
                '}';
    }
}
