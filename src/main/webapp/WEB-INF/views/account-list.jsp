
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>All Bank Accounts</title>
</head>
<body>

    <h1>All Bank Accounts</h1>

    <table border="1">
        <tr>
            <th>Customer Name</th>
            <th>Account Number</th>
            <th>Balance</th>
            <th>Account Type</th>
            <th>Account Category</th>
        </tr>

        <c:forEach var="account" items="${accounts}">
            <tr>
                <td>${account.customerName}</td>
                <td>${account.accountNumber}</td>
                <td>${account.balance}</td>
                <td>${account.accountType}</td>
                <td>
                    <c:if test="${account.balance > 6000}">
                        Premium Balance
                    </c:if>

                    <c:if test="${account.balance <= 6000}">
                        Regular Balance
                    </c:if>
                </td>
            </tr>
        </c:forEach>

    </table>

</body>
</html>
