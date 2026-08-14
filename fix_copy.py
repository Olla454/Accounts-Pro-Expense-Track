import re

with open("app/src/main/java/com/example/presentation/dashboard/DashboardViewModel.kt", "r") as f:
    content = f.read()

content = content.replace("tx.copy(amount = (tx.amount * rate).toLong())", "tx.copy(transaction = tx.transaction.copy(amount = (tx.transaction.amount * rate).toLong()))")

with open("app/src/main/java/com/example/presentation/dashboard/DashboardViewModel.kt", "w") as f:
    f.write(content)
