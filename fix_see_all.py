with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "r") as f:
    content = f.read()

target = """            item {
                Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    color = FintechTheme.colors.textPrimary,
                    modifier = Modifier.padding(horizontal = FintechTheme.spacing.md)
                )
                Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))
            }"""

replacement = """            item {
                Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = FintechTheme.spacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        color = FintechTheme.colors.textPrimary
                    )
                    if (uiState.hasMoreTransactions) {
                        TextButton(
                            onClick = { /* We don't have onHistoryClick in DashboardScreen yet! Wait, maybe we do? Let's check */ },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "See All",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))
            }"""

if target in content:
    content = content.replace(target, replacement)
else:
    print("Target not found!")

with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "w") as f:
    f.write(content)
