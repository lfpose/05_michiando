#!/bin/bash

# Ralph - Automated Implementation Script for MichiAndo
# This script runs amp in a loop to implement the app step by step
# Reference: https://ghuntley.com/ralph/

set -e  # Exit on any error

echo "🚀 Starting Ralph - MichiAndo Implementation Bot"
echo "================================================"
echo "ℹ️  Each iteration will implement exactly one step from the plan"
echo "ℹ️  Agent will read AGENTS.md for current step and instructions"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
NC='\033[0m' # No Color

# Configuration
MAX_ITERATIONS=25  # Safety limit (20 steps + buffer)
SLEEP_BETWEEN_RUNS=3  # Seconds to wait between runs
LOG_FILE="ralph.log"

# Initialize log
echo "$(date): Ralph started" > "$LOG_FILE"

# Function to get current step from AGENTS.md
get_current_step() {
    if grep -q "NEXT STEP TO IMPLEMENT" AGENTS.md; then
        grep "NEXT STEP TO IMPLEMENT" AGENTS.md | sed 's/.*`\(.*\)`.*/\1/'
    else
        echo "COMPLETE"
    fi
}

# Function to check if we're done
is_complete() {
    local step=$(get_current_step)
    if [[ "$step" == "COMPLETE" ]] || [[ "$step" == "step_21"* ]] || grep -q "MVP IMPLEMENTATION COMPLETE" AGENTS.md; then
        return 0
    else
        return 1
    fi
}

# Function to run amp with the implementation instruction
run_amp() {
    local iteration=$1
    
    echo -e "${BLUE}[Iteration $iteration]${NC} Running amp..."
    echo "$(date): Running amp iteration $iteration" >> "$LOG_FILE"
    
    # Core instruction for the agent
    local instruction="Read the AGENTS.md file and follow the instructions under 'CURRENT IMPLEMENTATION STATUS'. Implement ONLY the current step listed. After completing the step:

1. Test that it works as specified in the verification criteria
2. Make a commit with proper message format
3. Update AGENTS.md to mark step complete and advance to next step

Focus on incremental progress - implement exactly one step, no more, no less."
    
    # The core amp command - using -x for execute mode
    if amp -x "$instruction" 2>&1 | tee -a "$LOG_FILE"; then
        echo -e "${GREEN}✓ Amp run completed successfully${NC}"
        return 0
    else
        echo -e "${RED}✗ Amp run failed${NC}"
        return 1
    fi
}

# Function to check git status and verify progress
check_progress() {
    local iteration=$1
    
    echo -e "${YELLOW}[Iteration $iteration]${NC} Checking progress..."
    
    # Check if there are any changes
    if git diff --quiet && git diff --cached --quiet; then
        echo -e "${YELLOW}⚠ No changes detected - agent may be stuck or complete${NC}"
        return 1
    else
        echo -e "${GREEN}✓ Changes detected${NC}"
        
        # Show brief status
        echo "Changed files:"
        git diff --name-only
        git diff --cached --name-only
        
        return 0
    fi
}

# Function to check if step is actually complete
verify_step_completion() {
    local iteration=$1
    local current_step=$(get_current_step)
    
    echo -e "${BLUE}[Iteration $iteration]${NC} Current step: $current_step"
    
    # If step hasn't changed, agent may not have completed it properly
    # This is expected behavior - agent should update AGENTS.md when done
    return 0
}

# Function to display pretty step info
show_step_info() {
    local step=$(get_current_step)
    if [[ "$step" != "COMPLETE" && "$step" != "step_21"* ]]; then
        if [ -f "plan/$step" ]; then
            echo -e "${PURPLE}📋 Step Info:${NC}"
            # Show step title from the plan file
            head -1 "plan/$step" | sed 's/^# /  /' 
            echo ""
        fi
    fi
}

# Main loop
iteration=1
consecutive_failures=0

echo -e "${GREEN}Starting implementation loop...${NC}"
echo "Initial step: $(get_current_step)"
show_step_info

while [ $iteration -le $MAX_ITERATIONS ]; do
    echo ""
    echo "================================================"
    echo -e "${BLUE}ITERATION $iteration${NC}"
    echo "================================================"
    
    # Check if we're complete
    if is_complete; then
        echo -e "${GREEN}🎉 MVP IMPLEMENTATION COMPLETE!${NC}"
        echo "$(date): Implementation completed after $iteration iterations" >> "$LOG_FILE"
        break
    fi
    
    # Show current status
    current_step=$(get_current_step)
    echo -e "Current step: ${YELLOW}$current_step${NC}"
    show_step_info
    
    # Run amp
    if run_amp $iteration; then
        consecutive_failures=0
        
        # Check for progress
        if check_progress $iteration; then
            echo -e "${GREEN}✓ Progress made in iteration $iteration${NC}"
        else
            echo -e "${YELLOW}⚠ No changes in iteration $iteration${NC}"
        fi
        
        # Verify completion
        verify_step_completion $iteration
        
    else
        consecutive_failures=$((consecutive_failures + 1))
        echo -e "${RED}✗ Failure in iteration $iteration (consecutive: $consecutive_failures)${NC}"
        
        if [ $consecutive_failures -ge 3 ]; then
            echo -e "${RED}💥 Too many consecutive failures. Stopping.${NC}"
            echo "$(date): Stopped due to consecutive failures" >> "$LOG_FILE"
            break
        fi
    fi
    
    # Show git status
    echo ""
    echo "Git status:"
    git status --short
    
    # Wait before next iteration  
    if [ $iteration -lt $MAX_ITERATIONS ]; then
        echo ""
        echo -e "${BLUE}💤 Waiting ${SLEEP_BETWEEN_RUNS}s before next iteration...${NC}"
        echo -e "${PURPLE}   This gives the agent time to complete file operations${NC}"
        sleep $SLEEP_BETWEEN_RUNS
    fi
    
    iteration=$((iteration + 1))
done

# Final status
echo ""
echo "================================================"
echo -e "${BLUE}🏁 RALPH EXECUTION COMPLETE${NC}"
echo "================================================"
echo "Total iterations: $((iteration - 1))"
echo "Final step: $(get_current_step)"

if is_complete; then
    echo ""
    echo -e "${GREEN}🎉 SUCCESS: MVP implementation completed!${NC}"
    echo -e "${GREEN}✅ MichiAndo is ready for testing and deployment${NC}"
    echo ""
    echo -e "${PURPLE}📱 Next steps:${NC}"
    echo -e "   1. Test the app: ${YELLOW}npx expo start${NC}"
    echo -e "   2. Run on device for full testing"  
    echo -e "   3. Build for production when ready"
    echo ""
    exit 0
else
    echo ""
    echo -e "${YELLOW}⚠️  PARTIAL: Implementation incomplete after $((iteration - 1)) iterations${NC}"
    echo -e "${YELLOW}📋 Current step: $(get_current_step)${NC}"
    echo -e "${BLUE}📄 Check the log for details: ${LOG_FILE}${NC}"
    echo ""
    echo -e "${PURPLE}🔄 To continue:${NC}"
    echo -e "   1. Review any error messages above"
    echo -e "   2. Run ${YELLOW}./ralph.sh${NC} again to continue"
    echo -e "   3. Or manually implement the current step"
    echo ""
    exit 1
fi
