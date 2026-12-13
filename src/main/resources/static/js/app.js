
const API_BASE = "/api";

// Load account details
async function loadAccount() {
    try {
        const response = await fetch(`${API_BASE}/accounts/1`);

        if (!response.ok) {
            throw new Error("Unable to load account.");
        }

        const account = await response.json();

        document.getElementById("balance").textContent =
            "₹" + Number(account.balance).toLocaleString("en-IN", {
                minimumFractionDigits: 2
            });

        document.getElementById("accountNumber").textContent =
            account.accountNumber;

        document.getElementById("accountType").textContent =
            account.accountType;

        document.getElementById("accountId").textContent =
            account.accountId;

        document.getElementById("customerId").textContent =
            account.customerId;

    } catch (error) {
        showMessage(error.message, "danger");
    }
}

// Display success and error messages
function showMessage(message, type) {
    const messageBox = document.getElementById("message");

    messageBox.className = `alert alert-${type} mt-4`;
    messageBox.textContent = message;
}

// Refresh account and transaction information
async function refreshDashboard() {
    await loadAccount();
    await loadTransactions();
}

// Load account information when page opens
document.addEventListener("DOMContentLoaded", refreshDashboard);

// Load transaction history
async function loadTransactions() {
    const table = document.getElementById("transactionTable");

    try {
        const response = await fetch(
            `${API_BASE}/transactions/account/1`
        );

        if (!response.ok) {
            throw new Error("Unable to load transactions.");
        }

        const transactions = await response.json();

        table.innerHTML = "";

        if (transactions.length === 0) {
            table.innerHTML = `
                <tr>
                    <td colspan="5" class="text-center">
                        No transactions found.
                    </td>
                </tr>
            `;
            return;
        }

        transactions.forEach(transaction => {
            const row = document.createElement("tr");

            const date = transaction.createdAt
                ? new Date(transaction.createdAt).toLocaleString("en-IN")
                : "--";

            row.innerHTML = `
                <td>${transaction.transactionId}</td>
                <td>${transaction.transactionType}</td>
                <td>₹${Number(transaction.amount).toLocaleString("en-IN")}</td>
                <td>${transaction.status}</td>
                <td>${date}</td>
            `;

            table.appendChild(row);
        });

    } catch (error) {
        table.innerHTML = `
            <tr>
                <td colspan="5" class="text-center text-danger">
                    ${error.message}
                </td>
            </tr>
        `;
    }

}


// Handle banking operations
async function performTransaction(url, data, successMessage) {
    try {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(data)
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || "Transaction failed.");
        }

        showMessage(successMessage, "success");

        // Update balance and transaction history
        await refreshDashboard();

        return true;

    } catch (error) {
        showMessage(error.message, "danger");
        return false;
    }
}

// Deposit form
document.getElementById("depositForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const data = {
            accountId: Number(
                document.getElementById("depositAccount").value
            ),
            amount: Number(
                document.getElementById("depositAmount").value
            )
        };

        const success = await performTransaction(
            `${API_BASE}/banking/deposit`,
            data,
            "Deposit completed successfully!"
        );

        if (success) {
            this.reset();
            document.getElementById("depositAccount").value = 1;
        }
    });

// Withdrawal form
document.getElementById("withdrawForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const data = {
            accountId: Number(
                document.getElementById("withdrawAccount").value
            ),
            amount: Number(
                document.getElementById("withdrawAmount").value
            )
        };

        const success = await performTransaction(
            `${API_BASE}/banking/withdraw`,
            data,
            "Withdrawal completed successfully!"
        );

        if (success) {
            this.reset();
            document.getElementById("withdrawAccount").value = 1;
        }
    });

// Transfer form
document.getElementById("transferForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const data = {
            fromAccountId: Number(
                document.getElementById("fromAccount").value
            ),
            toAccountId: Number(
                document.getElementById("toAccount").value
            ),
            amount: Number(
                document.getElementById("transferAmount").value
            )
        };

        const success = await performTransaction(
            `${API_BASE}/banking/transfer`,
            data,
            "Money transferred successfully!"
        );

        if (success) {
            this.reset();
            document.getElementById("fromAccount").value = 1;
            document.getElementById("toAccount").value = 2;
        }
    });

