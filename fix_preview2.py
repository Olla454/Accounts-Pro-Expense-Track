import re

with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "r") as f:
    content = f.read()

# Replace the entire recentTransactions list in the preview
content = re.sub(r"recentTransactions = listOf\([\s\S]*?TransactionType.TRANSFER[\s\S]*?\)\n        \)", "recentTransactions = emptyList()", content)

with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "w") as f:
    f.write(content)
