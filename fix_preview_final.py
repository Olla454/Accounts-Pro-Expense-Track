with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "r") as f:
    content = f.read()

start_index = content.find("    recentTransactions = listOf(")
end_index = content.find("    )\n)\n", start_index) + 5

if start_index != -1 and end_index != -1 + 5:
    new_content = content[:start_index] + "    recentTransactions = emptyList()\n)" + content[end_index:]
    with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "w") as f:
        f.write(new_content)
